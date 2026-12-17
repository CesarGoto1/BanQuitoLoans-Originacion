package com.grupob.banquito.originacion.solicitud.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

@Entity
@Table(name = "eventosSolicitud", schema = "originacionCartera")
class EventoSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEventoSolicitud")
    private Integer idEventoSolicitud;

    @NotNull
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @NotNull
    @Size(max = 40)
    @Column(name = "tipo")
    private String tipo;

    @NotNull
    @Size(max = 4000)
    @Column(name = "datos")
    private String datos;

    @NotNull
    @Column(name = "ocurridoEn")
    private OffsetDateTime ocurridoEn;

    @NotNull
    @Size(max = 50)
    @Column(name = "usuarioCreacion", updatable = false)
    private String usuarioCreacion;

    @NotNull
    @Column(name = "fechaCreacion", updatable = false)
    private OffsetDateTime fechaCreacion;

    @Size(max = 50)
    @Column(name = "usuarioModificacion")
    private String usuarioModificacion;

    @Column(name = "fechaModificacion")
    private OffsetDateTime fechaModificacion;

    EventoSolicitud() {
    }

    Integer getIdEventoSolicitud() {
        return idEventoSolicitud;
    }

    void setIdEventoSolicitud(Integer idEventoSolicitud) {
        this.idEventoSolicitud = idEventoSolicitud;
    }

    Integer getIdSolicitud() {
        return idSolicitud;
    }

    void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    String getTipo() {
        return tipo;
    }

    void setTipo(String tipo) {
        this.tipo = tipo;
    }

    String getDatos() {
        return datos;
    }

    void setDatos(String datos) {
        this.datos = datos;
    }

    OffsetDateTime getOcurridoEn() {
        return ocurridoEn;
    }

    void setOcurridoEn(OffsetDateTime ocurridoEn) {
        this.ocurridoEn = ocurridoEn;
    }

    String getUsuarioCreacion() {
        return usuarioCreacion;
    }

    void setUsuarioCreacion(String usuarioCreacion) {
        this.usuarioCreacion = usuarioCreacion;
    }

    OffsetDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    void setFechaCreacion(OffsetDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    OffsetDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    void setFechaModificacion(OffsetDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
}
