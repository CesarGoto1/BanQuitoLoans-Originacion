package com.grupob.banquito.originacion.solicitud.internal;

import org.springframework.http.HttpStatus;

class SolicitudNoEncontradaException extends SolicitudException {

    SolicitudNoEncontradaException(Integer idSolicitud) {
        super(HttpStatus.NOT_FOUND, "Solicitud de crédito no encontrada",
                "No existe la solicitud de crédito " + idSolicitud + ".");
    }
}
