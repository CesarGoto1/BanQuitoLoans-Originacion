package com.grupob.banquito.originacion.simulacion.internal;

import static org.assertj.core.api.Assertions.assertThat;

import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadoraAmortizacionTest {

    private static final LocalDate DESEMBOLSO = LocalDate.of(2026, 10, 31);

    @Test
    void sistemaFrancesCancelaElCapitalExactamente() {
        List<CalculadoraAmortizacion.Cuota> cuotas = CalculadoraAmortizacion.calcular(
                new BigDecimal("3000.00"), new BigDecimal("0.1550"), 12, MetodoAmortizacion.FRANCES, DESEMBOLSO);

        assertThat(cuotas).hasSize(12);
        BigDecimal capital = cuotas.stream().map(CalculadoraAmortizacion.Cuota::capital)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(capital).isEqualByComparingTo("3000.00");
        assertThat(cuotas.getLast().saldoCapital()).isEqualByComparingTo("0.00");
    }

    @Test
    void sistemaAlemanMantieneCapitalConstanteYCuotasDecrecientes() {
        List<CalculadoraAmortizacion.Cuota> cuotas = CalculadoraAmortizacion.calcular(
                new BigDecimal("1200.00"), new BigDecimal("0.1200"), 12, MetodoAmortizacion.ALEMAN, DESEMBOLSO);

        assertThat(cuotas.getFirst().capital()).isEqualByComparingTo("100.00");
        assertThat(cuotas.getFirst().interes()).isGreaterThan(cuotas.getLast().interes());
        assertThat(cuotas.getLast().saldoCapital()).isEqualByComparingTo("0.00");
    }

    @Test
    void fechasDeVencimientoAvanzanUnMesPorCuota() {
        List<CalculadoraAmortizacion.Cuota> cuotas = CalculadoraAmortizacion.calcular(
                new BigDecimal("1000.00"), new BigDecimal("0.1500"), 6, MetodoAmortizacion.FRANCES, DESEMBOLSO);

        assertThat(cuotas.getFirst().fechaVencimiento()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(cuotas.getLast().fechaVencimiento()).isEqualTo(LocalDate.of(2027, 4, 30));
    }
}
