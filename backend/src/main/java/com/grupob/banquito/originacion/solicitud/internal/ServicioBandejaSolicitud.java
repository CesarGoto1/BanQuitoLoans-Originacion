package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.clientes.ClientePasivos;
import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioParametros;
import com.grupob.banquito.originacion.clientes.ServicioPasivos;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ServicioBandejaSolicitud {

    private static final String LIMITE_CUOTA = "PAR-09";
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final SolicitudRepository solicitudes;
    private final RegistroEventos eventos;
    private final ServicioPasivos pasivos;
    private final ServicioParametros parametros;
    private final ServicioFechaNegocio fechaNegocio;

    ServicioBandejaSolicitud(SolicitudRepository solicitudes, RegistroEventos eventos, ServicioPasivos pasivos,
                             ServicioParametros parametros, ServicioFechaNegocio fechaNegocio) {
        this.solicitudes = solicitudes;
        this.eventos = eventos;
        this.pasivos = pasivos;
        this.parametros = parametros;
        this.fechaNegocio = fechaNegocio;
    }

    Page<SolicitudBandejaResponse> listar(String estado, Pageable paginacion) {
        Map<Integer, Optional<ClientePasivos>> clientes = new HashMap<>();
        return solicitudes.findByEstadoSolicitud(interpretarEstado(estado), paginacion)
                .map(solicitud -> aBandeja(solicitud,
                        clientes.computeIfAbsent(solicitud.getIdCliente(), this::buscarCliente)));
    }

    SolicitudDetalleResponse detalle(Integer idSolicitud) {
        Solicitud solicitud = solicitudes.findById(idSolicitud)
                .orElseThrow(() -> new SolicitudNoEncontradaException(idSolicitud));
        return aDetalle(solicitud, buscarCliente(solicitud.getIdCliente()));
    }

    private Optional<ClientePasivos> buscarCliente(Integer idCliente) {
        try {
            return pasivos.buscarPorId(idCliente);
        } catch (ServicioNoDisponibleException excepcion) {
            return Optional.empty();
        }
    }

    private EstadoSolicitud interpretarEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            return EstadoSolicitud.REGISTRADA;
        }
        try {
            return EstadoSolicitud.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException excepcion) {
            return EstadoSolicitud.REGISTRADA;
        }
    }

    private SolicitudBandejaResponse aBandeja(Solicitud solicitud, Optional<ClientePasivos> cliente) {
        return new SolicitudBandejaResponse(solicitud.getIdSolicitud(), solicitud.getIdCliente(),
                solicitud.getCedulaCliente(), cliente.map(ClientePasivos::nombreCompleto).orElse(null),
                solicitud.getMontoSolicitado(), solicitud.getPlazoMeses(), solicitud.getSistemaAmortizacion().name(),
                solicitud.getDestinoCredito().name(), solicitud.getCuotaEvaluacionReferencial(),
                solicitud.getFechaSolicitud(), solicitud.getFechaHoraRegistro(), solicitud.getEstadoSolicitud().name());
    }

    private SolicitudDetalleResponse aDetalle(Solicitud solicitud, Optional<ClientePasivos> cliente) {
        BigDecimal ingresos = solicitud.getIngresosMensuales().setScale(2, RoundingMode.HALF_UP);
        BigDecimal gastos = solicitud.getGastosMensuales().setScale(2, RoundingMode.HALF_UP);
        BigDecimal remanente = ingresos.subtract(gastos);
        BigDecimal cuota = solicitud.getCuotaEvaluacionReferencial().setScale(2, RoundingMode.HALF_UP);
        BigDecimal factor = parametros.valor(LIMITE_CUOTA, fechaNegocio.actual());
        BigDecimal limite = factor.multiply(CIEN).setScale(2, RoundingMode.HALF_UP);
        BigDecimal porcentaje = BigDecimal.ZERO.setScale(2);
        BigDecimal cuotaMaxima = BigDecimal.ZERO.setScale(2);
        if (remanente.signum() > 0) {
            porcentaje = cuota.multiply(CIEN).divide(remanente, 2, RoundingMode.HALF_UP);
            cuotaMaxima = remanente.multiply(factor).setScale(2, RoundingMode.DOWN);
        }
        Optional<RegistroEventos.DictamenRegistrado> dictamen = eventos.ultimoDictamen(solicitud.getIdSolicitud());
        boolean valida = solicitud.getEstadoSolicitud() != EstadoSolicitud.PENDIENTE
                && dictamen.map(registro -> "APTO".equals(registro.dictamen())
                        || "REVISION_MANUAL".equals(registro.dictamen())).orElse(false);
        return new SolicitudDetalleResponse(solicitud.getIdSolicitud(), solicitud.getIdCliente(),
                solicitud.getCedulaCliente(), cliente.map(ClientePasivos::nombreCompleto).orElse(null),
                solicitud.getEstadoSolicitud().name(), solicitud.getFechaSolicitud(), solicitud.getFechaHoraRegistro(),
                solicitud.getMontoSolicitado(), solicitud.getPlazoMeses(), solicitud.getSistemaAmortizacion().name(),
                solicitud.getDestinoCredito().name(), cuota, ingresos, gastos, remanente, porcentaje, limite,
                cuotaMaxima, valida, mensaje(solicitud, dictamen, porcentaje),
                dictamen.map(RegistroEventos.DictamenRegistrado::dictamen).orElse(null),
                dictamen.map(RegistroEventos.DictamenRegistrado::motivo).orElse(null),
                dictamen.map(RegistroEventos.DictamenRegistrado::scoreBuro).orElse(null),
                solicitud.getUuidDictamenRiesgo(), solicitud.getTeaAsignada(),
                solicitud.getCuotaEvaluacionDefinitiva(), solicitud.getFechaResolucion(), solicitud.getMotivoRechazo());
    }

    private String mensaje(Solicitud solicitud, Optional<RegistroEventos.DictamenRegistrado> dictamen,
                           BigDecimal porcentaje) {
        if (solicitud.getEstadoSolicitud() == EstadoSolicitud.PENDIENTE) {
            return "Pendiente: el Buró o Evaluación de Riesgo no respondió. Vuelva a consultar el Buró.";
        }
        if (dictamen.isEmpty()) {
            return "Pendiente de evaluación de riesgo.";
        }
        RegistroEventos.DictamenRegistrado registro = dictamen.get();
        if ("REVISION_MANUAL".equals(registro.dictamen())) {
            return "Revisión manual: el cliente no tiene historial en el Buró. La decisión es del analista.";
        }
        if ("APTO".equals(registro.dictamen())) {
            return "Riesgo evaluó la solicitud como apta. La cuota referencial representa el "
                    + porcentaje.toPlainString().replace('.', ',') + " % del remanente mensual.";
        }
        return "Riesgo: " + registro.motivo();
    }
}
