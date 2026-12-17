package com.grupob.banquito.originacion.clientes;

import java.util.Optional;

public interface ServicioPasivos {

    Optional<ClientePasivos> buscarPorCedula(String cedula);

    Optional<ClientePasivos> buscarPorId(Integer idCliente);
}
