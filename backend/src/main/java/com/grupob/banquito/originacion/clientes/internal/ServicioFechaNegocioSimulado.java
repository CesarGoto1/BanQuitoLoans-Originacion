package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("simulado")
class ServicioFechaNegocioSimulado implements ServicioFechaNegocio {

    private final LocalDate fecha;

    ServicioFechaNegocioSimulado(@Value("${originacion.simulado.fecha-negocio}") LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    public LocalDate actual() {
        return fecha;
    }
}
