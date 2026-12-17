package com.grupob.banquito.originacion.solicitud.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

record SolicitudBandejaResponse(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        String nombreCliente,
        BigDecimal montoSolicitado,
        Integer plazoMeses,
        String sistemaAmortizacion,
        String destinoCredito,
        BigDecimal cuotaEvaluacionReferencial,
        LocalDate fechaSolicitud,
        OffsetDateTime fechaHoraRegistro,
        String estadoSolicitud) {
}
