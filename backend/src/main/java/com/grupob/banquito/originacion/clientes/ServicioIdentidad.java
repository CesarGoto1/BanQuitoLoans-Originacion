package com.grupob.banquito.originacion.clientes;

import java.util.Optional;

public interface ServicioIdentidad {

    Optional<UsuarioIdentificado> validar(String cedula);
}
