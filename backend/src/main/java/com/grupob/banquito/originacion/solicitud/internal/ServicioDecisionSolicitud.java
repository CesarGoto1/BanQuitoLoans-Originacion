package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioIdentidad;
import com.grupob.banquito.originacion.clientes.ServicioParametros;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.clientes.SolicitudEvaluacion;
import com.grupob.banquito.originacion.clientes.UsuarioIdentificado;
import com.grupob.banquito.originacion.simulacion.ServicioSimulacion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
class ServicioDecisionSolicitud {

    private static final String TEA_MAXIMA = "PAR-05";
    private static final String ANALISTA = "ANALISTA";

    private final SolicitudRepository solicitudes;
    private final DecisionSolicitudRepository decisiones;
    private final RegistroEventos eventos;
    private final ServicioIdentidad identidad;
    private final ServicioParametros parametros;
    private final ServicioRiesgo riesgo;
    private final ServicioSimulacion simulacion;
    private final ServicioFechaNegocio fechaNegocio;
    private final ServicioRegistroSolicitud registro;
    private final TransactionTemplate transaccion;

    ServicioDecisionSolicitud(SolicitudRepository solicitudes, DecisionSolicitudRepository decisiones,
                              RegistroEventos eventos, ServicioIdentidad identidad, ServicioParametros parametros,
                              ServicioRiesgo riesgo, ServicioSimulacion simulacion, ServicioFechaNegocio fechaNegocio,
                              ServicioRegistroSolicitud registro, PlatformTransactionManager transacciones) {
        this.registro = registro;
        this.solicitudes = solicitudes;
        this.decisiones = decisiones;
        this.eventos = eventos;
        this.identidad = identidad;
        this.parametros = parametros;
        this.riesgo = riesgo;
        this.simulacion = simulacion;
        this.fechaNegocio = fechaNegocio;
        this.transaccion = new TransactionTemplate(transacciones);
    }

    ResultadoDecision aprobar(Integer idSolicitud, String cedulaAnalista, BigDecimal tea) {
        validarAnalista(cedulaAnalista);
        Solicitud previa = buscar(idSolicitud);
        exigirRegistrada(previa);
        LocalDate fecha = fechaNegocio.actual();
        validarTea(tea, fecha);
        BigDecimal cuotaDefinitiva = simulacion.simularConTea(previa.getMontoSolicitado(), previa.getPlazoMeses(),
                previa.getSistemaAmortizacion(), tea).cuotaMasAlta().setScale(2, RoundingMode.HALF_UP);
        DictamenRiesgo dictamen = riesgo.evaluar(new SolicitudEvaluacion(idSolicitud, previa.getIdCliente(), previa.getCedulaCliente(),
                previa.getMontoSolicitado(), previa.getPlazoMeses(), cuotaDefinitiva, tea,
                previa.getIngresosMensuales(), previa.getGastosMensuales(), fecha));
        if (!dictamen.permiteAprobar()) {
            throw new ReglaDecisionException("El dictamen de riesgo no permite aprobar la solicitud: "
                    + dictamen.motivo());
        }
        return transaccion.execute(estado -> {
            Solicitud solicitud = solicitudes.buscarParaDecision(idSolicitud)
                    .orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
            exigirRegistrada(solicitud);
            solicitud.setTeaAsignada(tea.setScale(4, RoundingMode.UNNECESSARY));
            solicitud.setCuotaEvaluacionDefinitiva(cuotaDefinitiva);
            solicitud.setUuidDictamenRiesgo(dictamen.uuidDictamenRiesgo());
            solicitud.setEstadoSolicitud(EstadoSolicitud.APROBADA);
            solicitud.setMotivoRechazo(null);
            solicitud.setFechaResolucion(fecha);
            solicitud.registrarModificacion(cedulaAnalista);
            solicitudes.saveAndFlush(solicitud);
            eventos.registrarDictamen(idSolicitud, dictamen, cedulaAnalista);
            DecisionSolicitud decision = nuevaDecision(idSolicitud, dictamen.uuidDictamenRiesgo(), "APROBADA",
                    dictamen.motivo(), cedulaAnalista);
            decision.setTeaAutorizada(solicitud.getTeaAsignada());
            decisiones.save(decision);
            Map<String, Object> datos = new LinkedHashMap<>();
            datos.put("teaAsignada", solicitud.getTeaAsignada());
            datos.put("cuotaEvaluacionDefinitiva", cuotaDefinitiva);
            eventos.registrar(idSolicitud, RegistroEventos.SOLICITUD_APROBADA, datos, cedulaAnalista);
            return resultado(solicitud, decision);
        });
    }

    ResultadoDecision rechazar(Integer idSolicitud, String cedulaAnalista, String motivo) {
        validarAnalista(cedulaAnalista);
        Solicitud previa = buscar(idSolicitud);
        exigirRegistrada(previa);
        LocalDate fecha = fechaNegocio.actual();
        UUID uuidDictamen = previa.getUuidDictamenRiesgo() != null
                ? previa.getUuidDictamenRiesgo()
                : riesgo.evaluar(new SolicitudEvaluacion(idSolicitud, previa.getIdCliente(), previa.getCedulaCliente(),
                        previa.getMontoSolicitado(), previa.getPlazoMeses(), previa.getCuotaEvaluacionReferencial(),
                        previa.getTeaReferencial(), previa.getIngresosMensuales(), previa.getGastosMensuales(), fecha))
                .uuidDictamenRiesgo();
        String motivoLimpio = motivo.strip();
        return transaccion.execute(estado -> {
            Solicitud solicitud = solicitudes.buscarParaDecision(idSolicitud)
                    .orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
            exigirRegistrada(solicitud);
            solicitud.setUuidDictamenRiesgo(uuidDictamen);
            solicitud.setTeaAsignada(null);
            solicitud.setCuotaEvaluacionDefinitiva(null);
            solicitud.setEstadoSolicitud(EstadoSolicitud.RECHAZADA);
            solicitud.setMotivoRechazo(motivoLimpio);
            solicitud.setFechaResolucion(fecha);
            solicitud.registrarModificacion(cedulaAnalista);
            solicitudes.saveAndFlush(solicitud);
            DecisionSolicitud decision = nuevaDecision(idSolicitud, uuidDictamen, "RECHAZADA", motivoLimpio,
                    cedulaAnalista);
            decisiones.save(decision);
            eventos.registrar(idSolicitud, RegistroEventos.SOLICITUD_RECHAZADA,
                    Map.of("origen", ANALISTA, "motivo", motivoLimpio), cedulaAnalista);
            return resultado(solicitud, decision);
        });
    }

    private void validarAnalista(String cedula) {
        UsuarioIdentificado usuario = identidad.validar(cedula).orElseThrow(
                () -> new AccesoAnalistaDenegadoException("El analista no está registrado en el sistema."));
        if (!ANALISTA.equals(usuario.rol()) || !usuario.activo()) {
            throw new AccesoAnalistaDenegadoException("El usuario no tiene permiso de analista activo.");
        }
    }

    private Solicitud buscar(Integer idSolicitud) {
        if (idSolicitud == null || idSolicitud <= 0) {
            throw new SolicitudNoEncontradaException(idSolicitud);
        }
        return solicitudes.findById(idSolicitud).orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
    }

    Solicitud reevaluar(Integer idSolicitud, String cedulaAnalista) {
        validarAnalista(cedulaAnalista);
        buscar(idSolicitud);
        return registro.reevaluar(idSolicitud, cedulaAnalista);
    }

    private void exigirRegistrada(Solicitud solicitud) {
        if (solicitud.getEstadoSolicitud() == EstadoSolicitud.PENDIENTE) {
            throw new ReglaDecisionException("La solicitud está PENDIENTE de la consulta al Buró: "
                    + "vuelva a consultarlo antes de aprobarla o rechazarla.");
        }
        if (solicitud.getEstadoSolicitud() != EstadoSolicitud.REGISTRADA) {
            throw new ReglaDecisionException("La solicitud ya fue aprobada o rechazada.");
        }
    }

    private void validarTea(BigDecimal tea, LocalDate fecha) {
        if (tea == null || tea.signum() <= 0) {
            throw new ReglaDecisionException("La tasa de interés debe ser mayor que cero.");
        }
        if (tea.stripTrailingZeros().scale() > 4 || tea.compareTo(BigDecimal.TEN) >= 0) {
            throw new ReglaDecisionException("La tasa debe ser menor al 1000 % y tener máximo cuatro decimales.");
        }
        BigDecimal maxima = parametros.valor(TEA_MAXIMA, fecha);
        if (tea.compareTo(maxima) > 0) {
            throw new ReglaDecisionException("La tasa asignada supera la tasa máxima permitida.");
        }
    }

    private DecisionSolicitud nuevaDecision(Integer idSolicitud, UUID uuidDictamen, String resultado, String motivo,
                                            String cedulaAnalista) {
        OffsetDateTime ahora = OffsetDateTime.now();
        DecisionSolicitud decision = new DecisionSolicitud();
        decision.setIdSolicitud(idSolicitud);
        decision.setUuidDictamenRiesgo(uuidDictamen);
        decision.setResultado(resultado);
        decision.setOrigen(ANALISTA);
        decision.setMotivo(motivo);
        decision.setFechaDecision(ahora);
        decision.setUuidDecision(UUID.randomUUID());
        decision.setUsuarioCreacion(cedulaAnalista);
        decision.setFechaCreacion(ahora);
        return decision;
    }

    private ResultadoDecision resultado(Solicitud solicitud, DecisionSolicitud decision) {
        return new ResultadoDecision(solicitud.getIdSolicitud(), solicitud.getEstadoSolicitud().name(),
                solicitud.getTeaAsignada(), solicitud.getCuotaEvaluacionDefinitiva(), solicitud.getFechaResolucion(),
                solicitud.getMotivoRechazo(), decision.getUuidDecision(), solicitud.getUuidDictamenRiesgo());
    }
}
