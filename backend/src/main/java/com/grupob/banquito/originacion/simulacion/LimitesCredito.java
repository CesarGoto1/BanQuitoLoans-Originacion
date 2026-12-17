package com.grupob.banquito.originacion.simulacion;

import java.math.BigDecimal;

public record LimitesCredito(
        BigDecimal montoMinimo,
        BigDecimal montoMaximo,
        Integer plazoMinimoMeses,
        Integer plazoMaximoMeses) {
}
