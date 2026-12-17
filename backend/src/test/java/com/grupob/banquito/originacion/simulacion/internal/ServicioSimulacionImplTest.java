package com.grupob.banquito.originacion.simulacion.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioParametros;
import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import com.grupob.banquito.originacion.simulacion.SimulacionInvalidaException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServicioSimulacionImplTest {

    private ServicioSimulacionImpl servicio;

    @BeforeEach
    void preparar() {
        ServicioParametros parametros = new ServicioParametros() {
            @Override
            public Map<String, BigDecimal> valores(List<String> codigos, LocalDate fecha) {
                Map<String, BigDecimal> todos = Map.of(
                        "PAR-01", new BigDecimal("500"),
                        "PAR-02", new BigDecimal("30000"),
                        "PAR-03", new BigDecimal("6"),
                        "PAR-04", new BigDecimal("60"),
                        "PAR-06", new BigDecimal("0.1550"),
                        "PAR-07", new BigDecimal("0.0006"),
                        "PAR-08", new BigDecimal("0.005"));
                return todos;
            }
        };
        ServicioFechaNegocio fecha = () -> LocalDate.of(2026, 10, 31);
        servicio = new ServicioSimulacionImpl(parametros, fecha);
    }

    @Test
    void simulaConLosParametrosVigentes() {
        var simulacion = servicio.simular(new BigDecimal("3000.00"), 12, MetodoAmortizacion.FRANCES);

        assertThat(simulacion.cuotas()).hasSize(12);
        assertThat(simulacion.teaAsignada()).isEqualByComparingTo("0.1550");
        assertThat(simulacion.contribucionSolca()).isEqualByComparingTo("15.00");
        assertThat(simulacion.montoNeto()).isEqualByComparingTo("2985.00");
    }

    @Test
    void rechazaMontoFueraDeRango() {
        assertThatThrownBy(() -> servicio.simular(new BigDecimal("100.00"), 12, MetodoAmortizacion.FRANCES))
                .isInstanceOf(SimulacionInvalidaException.class);
    }

    @Test
    void rechazaPlazoFueraDeRango() {
        assertThatThrownBy(() -> servicio.simular(new BigDecimal("1000.00"), 120, MetodoAmortizacion.ALEMAN))
                .isInstanceOf(SimulacionInvalidaException.class);
    }

    @Test
    void exponeLosLimitesDeCredito() {
        var limites = servicio.limites();

        assertThat(limites.montoMinimo()).isEqualByComparingTo("500.00");
        assertThat(limites.plazoMaximoMeses()).isEqualTo(60);
    }
}
