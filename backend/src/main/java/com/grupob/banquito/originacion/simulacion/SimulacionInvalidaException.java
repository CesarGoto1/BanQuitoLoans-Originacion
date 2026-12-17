package com.grupob.banquito.originacion.simulacion;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class SimulacionInvalidaException extends ErrorResponseException {

    public SimulacionInvalidaException(String detalle) {
        super(HttpStatus.UNPROCESSABLE_CONTENT, crearProblema(detalle), null);
    }

    private static ProblemDetail crearProblema(String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, detalle);
        problema.setTitle("No se pudo procesar");
        return problema;
    }
}
