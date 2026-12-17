package com.grupob.banquito.originacion.clientes;

public record ClientePasivos(Integer idCliente, String cedula, String nombres, String apellidos) {

    public String nombreCompleto() {
        return nombres + " " + apellidos;
    }
}
