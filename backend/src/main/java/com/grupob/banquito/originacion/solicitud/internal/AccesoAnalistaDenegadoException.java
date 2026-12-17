package com.grupob.banquito.originacion.solicitud.internal;

import org.springframework.http.HttpStatus;

class AccesoAnalistaDenegadoException extends SolicitudException {

    AccesoAnalistaDenegadoException(String detalle) {
        super(HttpStatus.FORBIDDEN, "Acceso no autorizado", detalle);
    }
}
