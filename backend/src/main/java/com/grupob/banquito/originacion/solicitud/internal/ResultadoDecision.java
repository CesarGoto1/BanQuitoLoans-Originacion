package com.grupob.banquito.originacion.solicitud.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

record ResultadoDecision(
        Integer idSolicitud,
        String estadoSolicitud,
        BigDecimal teaAsignada,
        BigDecimal cuotaEvaluacionDefinitiva,
        LocalDate fechaResolucion,
        String motivoRechazo,
        UUID uuidDecision,
        UUID uuidDictamenRiesgo) {
}
