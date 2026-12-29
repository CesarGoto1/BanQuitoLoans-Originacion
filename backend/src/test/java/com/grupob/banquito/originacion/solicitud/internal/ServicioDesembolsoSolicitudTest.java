package com.grupob.banquito.originacion.solicitud.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grupob.banquito.originacion.solicitud.ResultadoDesembolsoSolicitud;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ServicioDesembolsoSolicitudTest {

    private final SolicitudRepository solicitudes = mock(SolicitudRepository.class);
    private final RegistroEventos eventos = mock(RegistroEventos.class);
    private final ServicioDesembolsoSolicitud servicio = new ServicioDesembolsoSolicitud(solicitudes, eventos);
    private final Solicitud solicitud = new Solicitud();

    @Test
    void solicitudAprobadaPasaADesembolsada() {
        solicitud.setEstadoSolicitud(EstadoSolicitud.APROBADA);
        when(solicitudes.buscarParaDecision(6)).thenReturn(Optional.of(solicitud));
        assertThat(servicio.registrarDesembolso(6, "OP-2026-000006", "1799999901"))
                .isEqualTo(ResultadoDesembolsoSolicitud.DESEMBOLSADA);
        assertThat(solicitud.getEstadoSolicitud()).isEqualTo(EstadoSolicitud.DESEMBOLSADA);
        verify(eventos).registrar(eq(6), eq(RegistroEventos.SOLICITUD_DESEMBOLSADA), anyMap(), eq("1799999901"));
    }

    @Test
    void segundoAvisoEsRepetidoYNoRegistraOtroEvento() {
        solicitud.setEstadoSolicitud(EstadoSolicitud.DESEMBOLSADA);
        when(solicitudes.buscarParaDecision(6)).thenReturn(Optional.of(solicitud));
        assertThat(servicio.registrarDesembolso(6, "OP-2026-000006", "1799999901"))
                .isEqualTo(ResultadoDesembolsoSolicitud.REPETIDO);
        verify(eventos, never()).registrar(any(), any(), anyMap(), any());
    }

    @Test
    void soloSeDesembolsaUnaSolicitudAprobadaQueExiste() {
        solicitud.setEstadoSolicitud(EstadoSolicitud.REGISTRADA);
        when(solicitudes.buscarParaDecision(6)).thenReturn(Optional.of(solicitud));
        when(solicitudes.buscarParaDecision(7)).thenReturn(Optional.empty());
        assertThat(servicio.registrarDesembolso(6, "OP-2026-000006", "1799999901"))
                .isEqualTo(ResultadoDesembolsoSolicitud.NO_APROBADA);
        assertThat(servicio.registrarDesembolso(7, "OP-2026-000007", "1799999901"))
                .isEqualTo(ResultadoDesembolsoSolicitud.NO_EXISTE);
        verify(solicitudes, never()).saveAndFlush(any());
    }
}
