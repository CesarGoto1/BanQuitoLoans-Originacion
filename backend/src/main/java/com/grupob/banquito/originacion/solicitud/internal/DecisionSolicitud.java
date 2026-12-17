package com.grupob.banquito.originacion.solicitud.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "decisionesSolicitud", schema = "originacionCartera")
class DecisionSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idDecision")
    private Integer idDecision;

    @NotNull
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @NotNull
    @Column(name = "uuidDictamenRiesgo")
    private UUID uuidDictamenRiesgo;

    @NotNull
    @Size(max = 15)
    @Column(name = "resultado")
    private String resultado;

    @NotNull
    @Size(max = 25)
    @Column(name = "origen")
    private String origen;

    @Size(max = 4000)
    @Column(name = "motivo")
    private String motivo;

    @Column(name = "teaAutorizada")
    private BigDecimal teaAutorizada;

    @Column(name = "idAnalista")
    private Integer idAnalista;

    @NotNull
    @Column(name = "fechaDecision")
    private OffsetDateTime fechaDecision;

    @NotNull
    @Column(name = "uuidDecision")
    private UUID uuidDecision;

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

    DecisionSolicitud() {
    }

    Integer getIdDecision() {
        return idDecision;
    }

    void setIdDecision(Integer idDecision) {
        this.idDecision = idDecision;
    }

    Integer getIdSolicitud() {
        return idSolicitud;
    }

    void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    UUID getUuidDictamenRiesgo() {
        return uuidDictamenRiesgo;
    }

    void setUuidDictamenRiesgo(UUID uuidDictamenRiesgo) {
        this.uuidDictamenRiesgo = uuidDictamenRiesgo;
    }

    String getResultado() {
        return resultado;
    }

    void setResultado(String resultado) {
        this.resultado = resultado;
    }

    String getOrigen() {
        return origen;
    }

    void setOrigen(String origen) {
        this.origen = origen;
    }

    String getMotivo() {
        return motivo;
    }

    void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    BigDecimal getTeaAutorizada() {
        return teaAutorizada;
    }

    void setTeaAutorizada(BigDecimal teaAutorizada) {
        this.teaAutorizada = teaAutorizada;
    }

    Integer getIdAnalista() {
        return idAnalista;
    }

    void setIdAnalista(Integer idAnalista) {
        this.idAnalista = idAnalista;
    }

    OffsetDateTime getFechaDecision() {
        return fechaDecision;
    }

    void setFechaDecision(OffsetDateTime fechaDecision) {
        this.fechaDecision = fechaDecision;
    }

    UUID getUuidDecision() {
        return uuidDecision;
    }

    void setUuidDecision(UUID uuidDecision) {
        this.uuidDecision = uuidDecision;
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
