package com.grupob.banquito.originacion.solicitud.internal;

import org.springframework.http.HttpStatus;

class ReglaDecisionException extends SolicitudException {

    ReglaDecisionException(String detalle) {
        super(HttpStatus.CONFLICT, "No se puede resolver la solicitud", detalle);
    }
}
