package com.grupob.banquito.originacion.simulacion.internal;

import com.grupob.banquito.originacion.simulacion.LimitesCredito;
import com.grupob.banquito.originacion.simulacion.ServicioSimulacion;
import com.grupob.banquito.originacion.simulacion.SimulacionPrestamo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Simulación", description = "Simulación de préstamos y límites vigentes")
@RestController
class ControllerSimulacion {

    private final ServicioSimulacion servicioSimulacion;

    ControllerSimulacion(ServicioSimulacion servicioSimulacion) {
        this.servicioSimulacion = servicioSimulacion;
    }

    @Operation(summary = "Simula un préstamo con la TEA referencial y devuelve su tabla proyectada sin guardar nada")
    @PostMapping("/api/simulaciones-prestamo")
    SimulacionPrestamo simular(@Valid @RequestBody PeticionSimulacion peticion) {
        return servicioSimulacion.simular(peticion.monto(), peticion.plazoMeses(), peticion.metodoAmortizacion());
    }

    @Operation(summary = "Devuelve los rangos de monto y plazo vigentes a la fecha de negocio")
    @GetMapping("/api/limites-credito")
    LimitesCredito limites() {
        return servicioSimulacion.limites();
    }
}
