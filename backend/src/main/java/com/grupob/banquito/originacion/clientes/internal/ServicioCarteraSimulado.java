package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.ServicioCartera;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("simulado")
class ServicioCarteraSimulado implements ServicioCartera {

    @Override
    public boolean clienteConMora(String cedulaCliente) {
        return false;
    }
}
