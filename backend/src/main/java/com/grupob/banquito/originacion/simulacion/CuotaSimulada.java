package com.grupob.banquito.originacion.simulacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuotaSimulada(
        Integer numeroCuota,
        LocalDate fechaVencimiento,
        BigDecimal capital,
        BigDecimal interes,
        BigDecimal seguro,
        BigDecimal total,
        BigDecimal saldoCapital) {
}
