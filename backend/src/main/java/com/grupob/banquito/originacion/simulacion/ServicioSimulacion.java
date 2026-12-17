package com.grupob.banquito.originacion.simulacion;

import java.math.BigDecimal;

public interface ServicioSimulacion {

    LimitesCredito limites();

    SimulacionPrestamo simular(BigDecimal monto, Integer plazoMeses, MetodoAmortizacion metodo);

    SimulacionPrestamo simularConTea(BigDecimal monto, Integer plazoMeses, MetodoAmortizacion metodo, BigDecimal tea);
}
