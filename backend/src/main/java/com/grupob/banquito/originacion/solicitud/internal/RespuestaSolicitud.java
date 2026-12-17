package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

record RespuestaSolicitud(
        Integer idSolicitud,
        Integer idCliente,
        BigDecimal monto,
        Integer plazoMeses,
        MetodoAmortizacion metodoAmortizacion,
        DestinoCredito destinoCredito,
        BigDecimal ingresosMensuales,
        BigDecimal gastosMensuales,
        LocalDate fechaSolicitud,
        OffsetDateTime fechaHoraRegistro,
        BigDecimal cuotaEvaluacionReferencial,
        BigDecimal tasaAsignada,
        EstadoSolicitud estadoSolicitud,
        LocalDate fechaResolucion,
        String motivoRechazo,
        UUID uuidDictamenRiesgo) {

    static RespuestaSolicitud desde(Solicitud solicitud) {
        return new RespuestaSolicitud(solicitud.getIdSolicitud(), solicitud.getIdCliente(),
                solicitud.getMontoSolicitado(), solicitud.getPlazoMeses(), solicitud.getSistemaAmortizacion(),
                solicitud.getDestinoCredito(), solicitud.getIngresosMensuales(), solicitud.getGastosMensuales(),
                solicitud.getFechaSolicitud(), solicitud.getFechaHoraRegistro(), solicitud.getCuotaEvaluacionReferencial(),
                solicitud.getTeaAsignada(), solicitud.getEstadoSolicitud(), solicitud.getFechaResolucion(),
                solicitud.getMotivoRechazo(), solicitud.getUuidDictamenRiesgo());
    }
}
