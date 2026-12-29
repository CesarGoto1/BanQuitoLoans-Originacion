package com.grupob.banquito.originacion.solicitud.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioCartera;
import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioPasivos;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.simulacion.ServicioSimulacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;

class ServicioRegistroSolicitudTest {

    private static final int ID_SOLICITUD = 7;

    private final SolicitudRepository solicitudes = mock(SolicitudRepository.class);
    private final ServicioRiesgo riesgo = mock(ServicioRiesgo.class);
    private final ServicioFechaNegocio fechaNegocio = mock(ServicioFechaNegocio.class);
    private final ServicioRegistroSolicitud servicio = new ServicioRegistroSolicitud(solicitudes,
            mock(DecisionSolicitudRepository.class), mock(RegistroEventos.class), mock(ServicioPasivos.class),
            mock(ServicioCartera.class), riesgo, mock(ServicioSimulacion.class), fechaNegocio,
            mock(PlatformTransactionManager.class));
    private final Solicitud solicitud = new Solicitud();

    @BeforeEach
    void preparar() {
        solicitud.setIdSolicitud(ID_SOLICITUD);
        solicitud.setIdCliente(1);
        solicitud.setCedulaCliente("1700000001");
        solicitud.setMontoSolicitado(new BigDecimal("10000.00"));
        solicitud.setPlazoMeses(12);
        solicitud.setCuotaEvaluacionReferencial(new BigDecimal("911.44"));
        solicitud.setTeaReferencial(new BigDecimal("0.1550"));
        solicitud.setIngresosMensuales(new BigDecimal("3500.00"));
        solicitud.setGastosMensuales(new BigDecimal("1200.00"));
        solicitud.setEstadoSolicitud(EstadoSolicitud.PENDIENTE);
        when(solicitudes.findById(ID_SOLICITUD)).thenReturn(Optional.of(solicitud));
        when(solicitudes.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(fechaNegocio.actual()).thenReturn(LocalDate.of(2026, 10, 31));
    }

    @Test
    void pendienteConBuroAptoPasaARegistrada() {
        when(riesgo.evaluar(any())).thenReturn(dictamen("APTO"));
        assertThat(servicio.reevaluar(ID_SOLICITUD, "1712345678").getEstadoSolicitud())
                .isEqualTo(EstadoSolicitud.REGISTRADA);
    }

    @Test
    void pendienteSinHistorialPasaARegistradaParaRevisionManual() {
        when(riesgo.evaluar(any())).thenReturn(dictamen("REVISION_MANUAL"));
        assertThat(servicio.reevaluar(ID_SOLICITUD, "1712345678").getEstadoSolicitud())
                .isEqualTo(EstadoSolicitud.REGISTRADA);
    }

    @Test
    void buroTodaviaCaidoSigueDejandolaPendiente() {
        when(riesgo.evaluar(any())).thenReturn(dictamen("INDETERMINADO"));
        assertThat(servicio.reevaluar(ID_SOLICITUD, "1712345678").getEstadoSolicitud())
                .isEqualTo(EstadoSolicitud.PENDIENTE);
    }

    @Test
    void riesgoNoDisponibleDejaLaSolicitudPendiente() {
        when(riesgo.evaluar(any())).thenThrow(new ServicioNoDisponibleException("Evaluación de Riesgo",
                new RuntimeException("UNAVAILABLE")));
        assertThat(servicio.reevaluar(ID_SOLICITUD, "1712345678").getEstadoSolicitud())
                .isEqualTo(EstadoSolicitud.PENDIENTE);
    }

    @Test
    void buroConScoreBajoRechazaLaSolicitud() {
        when(riesgo.evaluar(any())).thenReturn(dictamen("NO_APTO"));
        assertThat(servicio.reevaluar(ID_SOLICITUD, "1712345678").getEstadoSolicitud())
                .isEqualTo(EstadoSolicitud.RECHAZADA);
    }

    @Test
    void soloSeReevaluanSolicitudesPendientes() {
        solicitud.setEstadoSolicitud(EstadoSolicitud.REGISTRADA);
        assertThatThrownBy(() -> servicio.reevaluar(ID_SOLICITUD, "1712345678"))
                .isInstanceOf(ReglaDecisionException.class);
    }

    private DictamenRiesgo dictamen(String valor) {
        return new DictamenRiesgo(UUID.randomUUID(), valor, "motivo de prueba", null);
    }
}
