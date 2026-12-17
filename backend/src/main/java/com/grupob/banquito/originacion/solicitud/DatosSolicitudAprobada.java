package com.grupob.banquito.originacion.solicitud;

import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record DatosSolicitudAprobada(
        Integer idSolicitud,
        Integer idCliente,
        String cedulaCliente,
        BigDecimal montoAprobado,
        Integer plazoMeses,
        MetodoAmortizacion sistemaAmortizacion,
        BigDecimal teaAsignada,
        BigDecimal cuotaEvaluacionDefinitiva,
        String destinoCredito,
        UUID uuidDecision,
        UUID uuidDictamenRiesgo,
        LocalDate fechaResolucion) {
}
