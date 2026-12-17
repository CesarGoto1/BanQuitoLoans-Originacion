package com.grupob.banquito.originacion.solicitud;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ConsultaSolicitudes {

    Optional<DatosSolicitudAprobada> obtenerAprobada(Integer idSolicitud);

    Page<DatosSolicitudAprobada> listarAprobadas(Pageable paginacion);
}
