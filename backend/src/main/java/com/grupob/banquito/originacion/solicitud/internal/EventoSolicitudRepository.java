package com.grupob.banquito.originacion.solicitud.internal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface EventoSolicitudRepository extends JpaRepository<EventoSolicitud, Integer> {

    Optional<EventoSolicitud> findFirstByIdSolicitudAndTipoOrderByIdEventoSolicitudDesc(Integer idSolicitud, String tipo);
}
