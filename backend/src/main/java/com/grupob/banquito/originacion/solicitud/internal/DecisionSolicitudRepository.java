package com.grupob.banquito.originacion.solicitud.internal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface DecisionSolicitudRepository extends JpaRepository<DecisionSolicitud, Integer> {

    Optional<DecisionSolicitud> findByIdSolicitud(Integer idSolicitud);

    List<DecisionSolicitud> findByIdSolicitudIn(Collection<Integer> idsSolicitud);
}
