package com.grupob.banquito.originacion.clientes;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SolicitudEvaluacion(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        BigDecimal monto,
        Integer plazoMeses,
        BigDecimal cuotaProyectada,
        BigDecimal teaAplicada,
        BigDecimal ingresosMensuales,
        BigDecimal gastosMensuales,
        LocalDate fechaCorte) {
}
