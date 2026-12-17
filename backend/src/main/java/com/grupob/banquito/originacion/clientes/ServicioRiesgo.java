package com.grupob.banquito.originacion.clientes;

public interface ServicioRiesgo {

    DictamenRiesgo evaluar(SolicitudEvaluacion solicitud);
}
