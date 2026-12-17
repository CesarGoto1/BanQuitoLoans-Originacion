package com.grupob.banquito.originacion.solicitud.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Solicitudes de crédito", description = "Solicitudes del cliente")
@RestController
@RequestMapping("/api/solicitudes-credito")
class ControllerSolicitudCliente {

    private final ServicioRegistroSolicitud servicioRegistro;

    ControllerSolicitudCliente(ServicioRegistroSolicitud servicioRegistro) {
        this.servicioRegistro = servicioRegistro;
    }

    @Operation(summary = "Registra la solicitud del cliente y pide el dictamen de riesgo")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RespuestaSolicitud registrar(@RequestHeader("X-Identificacion") String cedula,
                                 @Valid @RequestBody PeticionSolicitud peticion) {
        return RespuestaSolicitud.desde(servicioRegistro.registrar(cedula.trim(), peticion));
    }

    @Operation(summary = "Solicitudes del cliente, con filtro opcional por estado, una página a la vez")
    @GetMapping
    Page<RespuestaSolicitud> listar(
            @RequestHeader("X-Identificacion") String cedula,
            @RequestParam(name = "estado", required = false) EstadoSolicitud estado,
            @PageableDefault(size = 10, sort = "fechaHoraRegistro", direction = Sort.Direction.DESC) Pageable paginacion) {
        return servicioRegistro.listar(cedula.trim(), estado, paginacion).map(RespuestaSolicitud::desde);
    }
}
