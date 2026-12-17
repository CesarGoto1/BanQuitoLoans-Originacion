package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.solicitud.ConsultaSolicitudes;
import com.grupob.banquito.originacion.solicitud.DatosSolicitudAprobada;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class ConsultaSolicitudesImpl implements ConsultaSolicitudes {

    private final SolicitudRepository solicitudes;
    private final DecisionSolicitudRepository decisiones;

    ConsultaSolicitudesImpl(SolicitudRepository solicitudes, DecisionSolicitudRepository decisiones) {
        this.solicitudes = solicitudes;
        this.decisiones = decisiones;
    }

    @Override
    public Optional<DatosSolicitudAprobada> obtenerAprobada(Integer idSolicitud) {
        return solicitudes.findById(idSolicitud)
                .filter(solicitud -> solicitud.getEstadoSolicitud() == EstadoSolicitud.APROBADA)
                .flatMap(solicitud -> decisiones.findByIdSolicitud(idSolicitud)
                        .map(decision -> convertir(solicitud, decision)));
    }

    @Override
    public Page<DatosSolicitudAprobada> listarAprobadas(Pageable paginacion) {
        Page<Solicitud> pagina = solicitudes.findByEstadoSolicitud(EstadoSolicitud.APROBADA, paginacion);
        List<Integer> ids = pagina.getContent().stream().map(Solicitud::getIdSolicitud).toList();
        Map<Integer, DecisionSolicitud> porSolicitud = decisiones.findByIdSolicitudIn(ids).stream()
                .collect(Collectors.toMap(DecisionSolicitud::getIdSolicitud, Function.identity()));
        return pagina.map(solicitud -> convertir(solicitud, porSolicitud.get(solicitud.getIdSolicitud())));
    }

    private DatosSolicitudAprobada convertir(Solicitud solicitud, DecisionSolicitud decision) {
        return new DatosSolicitudAprobada(solicitud.getIdSolicitud(), solicitud.getIdCliente(),
                solicitud.getCedulaCliente(), solicitud.getMontoSolicitado(), solicitud.getPlazoMeses(),
                solicitud.getSistemaAmortizacion(), solicitud.getTeaAsignada(), solicitud.getCuotaEvaluacionDefinitiva(),
                solicitud.getDestinoCredito().name(), decision == null ? null : decision.getUuidDecision(),
                solicitud.getUuidDictamenRiesgo(), solicitud.getFechaResolucion());
    }
}
