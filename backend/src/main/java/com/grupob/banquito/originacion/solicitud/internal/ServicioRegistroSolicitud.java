package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.clientes.ClientePasivos;
import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioCartera;
import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioPasivos;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.clientes.SolicitudEvaluacion;
import com.grupob.banquito.originacion.simulacion.ServicioSimulacion;
import com.grupob.banquito.originacion.simulacion.SimulacionPrestamo;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class ServicioRegistroSolicitud {

    private static final String EVALUACION_AUTOMATICA = "EVALUACION_AUTOMATICA";

    private final SolicitudRepository solicitudes;
    private final DecisionSolicitudRepository decisiones;
    private final RegistroEventos eventos;
    private final ServicioPasivos pasivos;
    private final ServicioCartera cartera;
    private final ServicioRiesgo riesgo;
    private final ServicioSimulacion simulacion;
    private final ServicioFechaNegocio fechaNegocio;
    private final TransactionTemplate transaccion;

    ServicioRegistroSolicitud(SolicitudRepository solicitudes, DecisionSolicitudRepository decisiones,
                              RegistroEventos eventos, ServicioPasivos pasivos, ServicioCartera cartera,
                              ServicioRiesgo riesgo, ServicioSimulacion simulacion, ServicioFechaNegocio fechaNegocio,
                              PlatformTransactionManager transacciones) {
        this.solicitudes = solicitudes;
        this.decisiones = decisiones;
        this.eventos = eventos;
        this.pasivos = pasivos;
        this.cartera = cartera;
        this.riesgo = riesgo;
        this.simulacion = simulacion;
        this.fechaNegocio = fechaNegocio;
        this.transaccion = new TransactionTemplate(transacciones);
    }

    Solicitud registrar(String cedula, PeticionSolicitud peticion) {
        SimulacionPrestamo simulada = simulacion.simular(peticion.monto(), peticion.plazoMeses(),
                peticion.metodoAmortizacion());
        ClientePasivos cliente = clientePorCedula(cedula);
        if (cartera.clienteConMora(cedula)) {
            throw new SolicitudException(HttpStatus.UNPROCESSABLE_CONTENT, "No se pudo procesar",
                    "Tienes una operación con días de mora, por eso no puedes registrar una nueva solicitud.");
        }
        if (solicitudes.existsByIdClienteAndEstadoSolicitud(cliente.idCliente(), EstadoSolicitud.REGISTRADA)
                || solicitudes.existsByIdClienteAndEstadoSolicitud(cliente.idCliente(), EstadoSolicitud.PENDIENTE)) {
            throw new SolicitudException(HttpStatus.UNPROCESSABLE_CONTENT, "No se pudo procesar",
                    "Ya tienes una solicitud pendiente de revisión.");
        }
        LocalDate fecha = fechaNegocio.actual();
        Solicitud registrada = transaccion.execute(estado -> persistir(cliente, peticion, simulada, fecha));
        return evaluarYAplicar(registrada, fecha, cedula);
    }

    Solicitud reevaluar(Integer idSolicitud, String usuario) {
        Solicitud previa = solicitudes.findById(idSolicitud).orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
        if (previa.getEstadoSolicitud() != EstadoSolicitud.PENDIENTE) {
            throw new ReglaDecisionException("Solo se puede volver a consultar el Buró en una solicitud PENDIENTE.");
        }
        return evaluarYAplicar(previa, fechaNegocio.actual(), usuario);
    }

    private Solicitud evaluarYAplicar(Solicitud solicitud, LocalDate fecha, String usuario) {
        Integer idSolicitud = solicitud.getIdSolicitud();
        DictamenRiesgo dictamen;
        try {
            dictamen = riesgo.evaluar(new SolicitudEvaluacion(idSolicitud, solicitud.getIdCliente(),
                    solicitud.getCedulaCliente(), solicitud.getMontoSolicitado(), solicitud.getPlazoMeses(),
                    solicitud.getCuotaEvaluacionReferencial(), solicitud.getTeaReferencial(),
                    solicitud.getIngresosMensuales(), solicitud.getGastosMensuales(), fecha));
        } catch (ServicioNoDisponibleException excepcion) {
            return transaccion.execute(estado -> marcarPendiente(idSolicitud, usuario));
        }
        return transaccion.execute(estado -> aplicarDictamen(idSolicitud, dictamen, fecha, usuario));
    }

    private Solicitud marcarPendiente(Integer idSolicitud, String usuario) {
        Solicitud solicitud = solicitudes.findById(idSolicitud).orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
        eventos.registrar(idSolicitud, RegistroEventos.RIESGO_NO_DISPONIBLE,
                Map.of("detalle", "Evaluación de Riesgo no respondió."), usuario);
        solicitud.setEstadoSolicitud(EstadoSolicitud.PENDIENTE);
        solicitud.registrarModificacion(EVALUACION_AUTOMATICA);
        return solicitudes.save(solicitud);
    }

    Page<Solicitud> listar(String cedula, EstadoSolicitud estado, Pageable paginacion) {
        Integer idCliente = clientePorCedula(cedula).idCliente();
        return estado == null
                ? solicitudes.findByIdCliente(idCliente, paginacion)
                : solicitudes.findByIdClienteAndEstadoSolicitud(idCliente, estado, paginacion);
    }

    private ClientePasivos clientePorCedula(String cedula) {
        return pasivos.buscarPorCedula(cedula).orElseThrow(() -> new SolicitudException(HttpStatus.NOT_FOUND,
                "No se pudo procesar", "No existe un cliente con la cédula " + cedula + "."));
    }

    private Solicitud persistir(ClientePasivos cliente, PeticionSolicitud peticion, SimulacionPrestamo simulada,
                                LocalDate fecha) {
        OffsetDateTime ahora = OffsetDateTime.now();
        Solicitud solicitud = new Solicitud();
        solicitud.setIdCliente(cliente.idCliente());
        solicitud.setCedulaCliente(cliente.cedula());
        solicitud.setMontoSolicitado(peticion.monto());
        solicitud.setPlazoMeses(peticion.plazoMeses());
        solicitud.setSistemaAmortizacion(peticion.metodoAmortizacion());
        solicitud.setDestinoCredito(peticion.destinoCredito());
        solicitud.setIngresosMensuales(peticion.ingresosMensuales());
        solicitud.setGastosMensuales(peticion.gastosMensuales());
        solicitud.setTeaReferencial(simulada.teaAsignada().setScale(4, RoundingMode.HALF_UP));
        solicitud.setEstadoSolicitud(EstadoSolicitud.REGISTRADA);
        solicitud.setFechaSolicitud(fecha);
        solicitud.setCuotaEvaluacionReferencial(simulada.cuotaMasAlta().setScale(2, RoundingMode.HALF_UP));
        solicitud.setFechaHoraRegistro(ahora);
        solicitud.setUsuarioCreacion(cliente.cedula());
        solicitud.setFechaCreacion(ahora);
        Solicitud guardada = solicitudes.save(solicitud);
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("monto", guardada.getMontoSolicitado());
        datos.put("plazoMeses", guardada.getPlazoMeses());
        datos.put("sistemaAmortizacion", guardada.getSistemaAmortizacion().name());
        eventos.registrar(guardada.getIdSolicitud(), RegistroEventos.SOLICITUD_REGISTRADA, datos, cliente.cedula());
        return guardada;
    }

    private Solicitud aplicarDictamen(Integer idSolicitud, DictamenRiesgo dictamen, LocalDate fecha, String usuario) {
        Solicitud solicitud = solicitudes.findById(idSolicitud).orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
        solicitud.setUuidDictamenRiesgo(dictamen.uuidDictamenRiesgo());
        eventos.registrarDictamen(idSolicitud, dictamen, usuario);
        if (dictamen.esNoApto()) {
            String motivo = recortar(dictamen.motivo(), 200);
            solicitud.setEstadoSolicitud(EstadoSolicitud.RECHAZADA);
            solicitud.setFechaResolucion(fecha);
            solicitud.setMotivoRechazo(motivo);
            OffsetDateTime ahora = OffsetDateTime.now();
            DecisionSolicitud decision = new DecisionSolicitud();
            decision.setIdSolicitud(idSolicitud);
            decision.setUuidDictamenRiesgo(dictamen.uuidDictamenRiesgo());
            decision.setResultado(EstadoSolicitud.RECHAZADA.name());
            decision.setOrigen(EVALUACION_AUTOMATICA);
            decision.setMotivo(dictamen.motivo());
            decision.setFechaDecision(ahora);
            decision.setUuidDecision(UUID.randomUUID());
            decision.setUsuarioCreacion(EVALUACION_AUTOMATICA);
            decision.setFechaCreacion(ahora);
            decisiones.save(decision);
            eventos.registrar(idSolicitud, RegistroEventos.SOLICITUD_RECHAZADA,
                    Map.of("origen", EVALUACION_AUTOMATICA, "motivo", motivo), EVALUACION_AUTOMATICA);
        } else if (dictamen.esIndeterminado()) {
            solicitud.setEstadoSolicitud(EstadoSolicitud.PENDIENTE);
            eventos.registrar(idSolicitud, RegistroEventos.SOLICITUD_PENDIENTE,
                    Map.of("motivo", recortar(dictamen.motivo(), 200)), EVALUACION_AUTOMATICA);
        } else {
            solicitud.setEstadoSolicitud(EstadoSolicitud.REGISTRADA);
        }
        solicitud.registrarModificacion(EVALUACION_AUTOMATICA);
        return solicitudes.save(solicitud);
    }

    private String recortar(String texto, int maximo) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= maximo ? texto : texto.substring(0, maximo);
    }
}
