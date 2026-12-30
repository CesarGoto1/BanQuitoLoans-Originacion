package com.grupob.banquito.originacion.solicitud.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Solicitudes del analista", description = "Bandeja, detalle y decisión")
@RestController
@RequestMapping("/api/analista/solicitudes")
class ControllerSolicitudAnalista {

    private final ServicioBandejaSolicitud servicioBandeja;
    private final ServicioDecisionSolicitud servicioDecision;

    ControllerSolicitudAnalista(ServicioBandejaSolicitud servicioBandeja, ServicioDecisionSolicitud servicioDecision) {
        this.servicioBandeja = servicioBandeja;
        this.servicioDecision = servicioDecision;
    }

    @Operation(summary = "Bandeja de solicitudes por estado")
    @GetMapping
    Page<SolicitudBandejaResponse> bandeja(
            @RequestParam(name = "estado", defaultValue = "REGISTRADA") String estado,
            @PageableDefault(size = 10, sort = "fechaHoraRegistro", direction = Sort.Direction.ASC) Pageable paginacion) {
        return servicioBandeja.listar(estado, paginacion);
    }

    @Operation(summary = "Detalle de una solicitud con el dictamen de riesgo")
    @GetMapping("/{idSolicitud}")
    SolicitudDetalleResponse detalle(@PathVariable Integer idSolicitud) {
        return servicioBandeja.detalle(idSolicitud);
    }

    @Operation(summary = "Aprueba la solicitud asignando la TEA")
    @PostMapping("/{idSolicitud}/aprobacion")
    ResponseEntity<ResultadoDecision> aprobar(@PathVariable Integer idSolicitud,
                                              @RequestHeader("X-Identificacion") String cedulaAnalista,
                                              @Valid @RequestBody PeticionAprobarPrestamo peticion) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(servicioDecision.aprobar(idSolicitud, cedulaAnalista.trim(), peticion.teaAsignada()));
    }

    @Operation(summary = "Vuelve a consultar el Buró de una solicitud PENDIENTE")
    @PostMapping("/{idSolicitud}/reevaluacion")
    ResponseEntity<RespuestaSolicitud> reevaluar(@PathVariable Integer idSolicitud,
                                                 @RequestHeader("X-Identificacion") String cedulaAnalista) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(RespuestaSolicitud.desde(servicioDecision.reevaluar(idSolicitud, cedulaAnalista.trim())));
    }

    @Operation(summary = "Rechaza la solicitud con un motivo")
    @PostMapping("/{idSolicitud}/rechazo")
    ResponseEntity<ResultadoDecision> rechazar(@PathVariable Integer idSolicitud,
                                               @RequestHeader("X-Identificacion") String cedulaAnalista,
                                               @Valid @RequestBody PeticionRechazarPrestamo peticion) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(servicioDecision.rechazar(idSolicitud, cedulaAnalista.trim(), peticion.motivoRechazo()));
    }
}
