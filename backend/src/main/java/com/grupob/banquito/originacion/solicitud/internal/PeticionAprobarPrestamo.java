package com.grupob.banquito.originacion.solicitud.internal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

record PeticionAprobarPrestamo(
        @NotNull(message = "La tasa de interés es obligatoria")
        @Positive(message = "La tasa de interés debe ser mayor que cero")
        @Digits(integer = 1, fraction = 4, message = "La tasa debe tener máximo cuatro decimales")
        BigDecimal teaAsignada) {
}
