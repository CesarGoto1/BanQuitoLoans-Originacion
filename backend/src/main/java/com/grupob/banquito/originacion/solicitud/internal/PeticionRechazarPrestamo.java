package com.grupob.banquito.originacion.solicitud.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record PeticionRechazarPrestamo(
        @NotBlank(message = "El motivo del rechazo es obligatorio")
        @Size(max = 200, message = "El motivo no puede superar los 200 caracteres")
        String motivoRechazo) {
}
