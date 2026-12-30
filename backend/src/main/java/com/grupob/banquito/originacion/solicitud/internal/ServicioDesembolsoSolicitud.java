package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.solicitud.DesembolsoSolicitudes;
import com.grupob.banquito.originacion.solicitud.ResultadoDesembolsoSolicitud;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ServicioDesembolsoSolicitud implements DesembolsoSolicitudes {

    private static final String USUARIO_SISTEMA = "gestion-cartera";

    private final SolicitudRepository solicitudes;
    private final RegistroEventos eventos;

    ServicioDesembolsoSolicitud(SolicitudRepository solicitudes, RegistroEventos eventos) {
        this.solicitudes = solicitudes;
        this.eventos = eventos;
    }

    @Override
    @Transactional
    public ResultadoDesembolsoSolicitud registrarDesembolso(Integer idSolicitud, String numeroOperacion, String usuario) {
        Optional<Solicitud> encontrada = solicitudes.buscarParaDecision(idSolicitud);
        if (encontrada.isEmpty()) {
            return ResultadoDesembolsoSolicitud.NO_EXISTE;
        }
        Solicitud solicitud = encontrada.get();
        if (solicitud.getEstadoSolicitud() == EstadoSolicitud.DESEMBOLSADA) {
            return ResultadoDesembolsoSolicitud.REPETIDO;
        }
        if (solicitud.getEstadoSolicitud() != EstadoSolicitud.APROBADA) {
            return ResultadoDesembolsoSolicitud.NO_APROBADA;
        }
        String responsable = usuario == null || usuario.isBlank() ? USUARIO_SISTEMA : usuario.trim();
        solicitud.setEstadoSolicitud(EstadoSolicitud.DESEMBOLSADA);
        solicitud.registrarModificacion(responsable);
        solicitudes.saveAndFlush(solicitud);
        eventos.registrar(idSolicitud, RegistroEventos.SOLICITUD_DESEMBOLSADA,
                Map.of("numeroOperacion", numeroOperacion == null ? "" : numeroOperacion), responsable);
        return ResultadoDesembolsoSolicitud.DESEMBOLSADA;
    }
}
