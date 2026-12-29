package com.grupob.banquito.originacion.solicitud;

public interface DesembolsoSolicitudes {

    ResultadoDesembolsoSolicitud registrarDesembolso(Integer idSolicitud, String numeroOperacion, String usuario);
}
