package com.grupob.banquito.originacion.simulacion;

import java.math.BigDecimal;
import java.util.List;

public record SimulacionPrestamo(
        BigDecimal monto,
        Integer plazoMeses,
        MetodoAmortizacion metodoAmortizacion,
        BigDecimal teaAsignada,
        BigDecimal tasaNominalAnual,
        BigDecimal seguroMensual,
        BigDecimal contribucionSolca,
        BigDecimal montoNeto,
        BigDecimal primeraCuota,
        BigDecimal ultimaCuota,
        BigDecimal interesTotal,
        BigDecimal seguroTotal,
        BigDecimal costoTotal,
        List<CuotaSimulada> cuotas) {

    public BigDecimal cuotaMasAlta() {
        return cuotas.stream().map(CuotaSimulada::total).max(BigDecimal::compareTo).orElseThrow();
    }
}
