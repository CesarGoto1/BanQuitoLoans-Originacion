package com.grupob.banquito.originacion.solicitud.internal;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

interface SolicitudRepository extends JpaRepository<Solicitud, Integer> {

    Page<Solicitud> findByEstadoSolicitud(EstadoSolicitud estado, Pageable paginacion);

    Page<Solicitud> findByIdCliente(Integer idCliente, Pageable paginacion);

    Page<Solicitud> findByIdClienteAndEstadoSolicitud(Integer idCliente, EstadoSolicitud estado, Pageable paginacion);

    boolean existsByIdClienteAndEstadoSolicitud(Integer idCliente, EstadoSolicitud estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "0"))
    @Query("select solicitud from Solicitud solicitud where solicitud.idSolicitud = :idSolicitud")
    Optional<Solicitud> buscarParaDecision(@Param("idSolicitud") Integer idSolicitud);
}
