package com.grupob.banquito.originacion.solicitud.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

class SolicitudException extends ErrorResponseException {

    SolicitudException(HttpStatus estado, String titulo, String detalle) {
        super(estado, crearProblema(estado, titulo, detalle), null);
    }

    private static ProblemDetail crearProblema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}
