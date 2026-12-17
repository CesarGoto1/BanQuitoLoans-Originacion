package com.grupob.banquito.originacion.solicitud.internal;

import java.util.stream.Collectors;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.grupob.banquito.originacion")
class ManejadorExcepcionSolicitud {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail datosInvalidos(MethodArgumentNotValidException excepcion) {
        String detalle = excepcion.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage()).distinct().sorted().collect(Collectors.joining(". "));
        return problema(HttpStatus.BAD_REQUEST, "Datos inválidos", detalle);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail cuerpoIlegible(Exception excepcion) {
        return problema(HttpStatus.BAD_REQUEST, "Datos inválidos",
                "Revisa el identificador y envía los campos con el formato correcto.");
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    ProblemDetail decisionConcurrente(PessimisticLockingFailureException excepcion) {
        return problema(HttpStatus.CONFLICT, "Solicitud en proceso de resolución",
                "Otro analista está resolviendo la solicitud. Actualiza el detalle antes de continuar.");
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        return problema;
    }
}
