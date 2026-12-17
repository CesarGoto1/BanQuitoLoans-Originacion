package com.grupob.banquito.originacion.clientes;

import java.math.BigDecimal;

public record SolicitudEvaluacion(
        Integer idSolicitud,
        String cedulaCliente,
        BigDecimal monto,
        Integer plazoMeses,
        BigDecimal cuotaProyectada,
        BigDecimal teaAplicada,
        BigDecimal ingresosMensuales,
        BigDecimal gastosMensuales) {
}
