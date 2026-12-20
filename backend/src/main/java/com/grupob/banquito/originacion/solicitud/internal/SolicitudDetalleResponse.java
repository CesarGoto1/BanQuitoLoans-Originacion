package com.grupob.banquito.originacion.solicitud.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

record SolicitudDetalleResponse(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        String nombreCliente,
        String estadoSolicitud,
        LocalDate fechaSolicitud,
        OffsetDateTime fechaHoraRegistro,
        BigDecimal montoSolicitado,
        Integer plazoMeses,
        String sistemaAmortizacion,
        String destinoCredito,
        BigDecimal cuotaEvaluacionReferencial,
        BigDecimal ingresosMensuales,
        BigDecimal gastosMensuales,
        BigDecimal ingresoRemanente,
        BigDecimal porcentajeImpactoCuota,
        BigDecimal limiteImpactoMaximo,
        BigDecimal cuotaMaximaAdmisible,
        boolean capacidadPagoValida,
        String mensajeCapacidadPago,
        String dictamenRiesgo,
        String motivoDictamenRiesgo,
        Integer scoreBuro,
        UUID uuidDictamenRiesgo,
        BigDecimal teaAsignada,
        BigDecimal cuotaEvaluacionDefinitiva,
        LocalDate fechaResolucion,
        String motivoRechazo) {
}
