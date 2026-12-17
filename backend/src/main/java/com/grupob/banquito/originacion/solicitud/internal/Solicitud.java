package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "solicitudes", schema = "originacionCartera")
class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @NotNull
    @Column(name = "idCliente")
    private Integer idCliente;

    @NotNull
    @Size(max = 10)
    @Column(name = "cedulaCliente")
    private String cedulaCliente;

    @NotNull
    @Column(name = "montoSolicitado")
    private BigDecimal montoSolicitado;

    @NotNull
    @Column(name = "plazoMeses")
    private Integer plazoMeses;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "sistemaAmortizacion")
    private MetodoAmortizacion sistemaAmortizacion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "destinoCredito")
    private DestinoCredito destinoCredito;

    @NotNull
    @Column(name = "ingresosMensuales")
    private BigDecimal ingresosMensuales;

    @NotNull
    @Column(name = "gastosMensuales")
    private BigDecimal gastosMensuales;

    @NotNull
    @Column(name = "teaReferencial")
    private BigDecimal teaReferencial;

    @Column(name = "teaAsignada")
    private BigDecimal teaAsignada;

    @Column(name = "uuidDictamenRiesgo")
    private UUID uuidDictamenRiesgo;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "estadoSolicitud")
    private EstadoSolicitud estadoSolicitud;

    @NotNull
    @Column(name = "fechaSolicitud")
    private LocalDate fechaSolicitud;

    @NotNull
    @Column(name = "cuotaEvaluacionReferencial")
    private BigDecimal cuotaEvaluacionReferencial;

    @Column(name = "cuotaEvaluacionDefinitiva")
    private BigDecimal cuotaEvaluacionDefinitiva;

    @Column(name = "idAnalista")
    private Integer idAnalista;

    @Size(max = 200)
    @Column(name = "motivoRechazo")
    private String motivoRechazo;

    @NotNull
    @Column(name = "fechaHoraRegistro")
    private OffsetDateTime fechaHoraRegistro;

    @Column(name = "fechaResolucion")
    private LocalDate fechaResolucion;

    @Version
    @Column(name = "version")
    private Integer version;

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

    Solicitud() {
    }

    Integer getIdSolicitud() {
        return idSolicitud;
    }

    void setIdSolicitud(Integer idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    Integer getIdCliente() {
        return idCliente;
    }

    void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    String getCedulaCliente() {
        return cedulaCliente;
    }

    void setCedulaCliente(String cedulaCliente) {
        this.cedulaCliente = cedulaCliente;
    }

    BigDecimal getMontoSolicitado() {
        return montoSolicitado;
    }

    void setMontoSolicitado(BigDecimal montoSolicitado) {
        this.montoSolicitado = montoSolicitado;
    }

    Integer getPlazoMeses() {
        return plazoMeses;
    }

    void setPlazoMeses(Integer plazoMeses) {
        this.plazoMeses = plazoMeses;
    }

    MetodoAmortizacion getSistemaAmortizacion() {
        return sistemaAmortizacion;
    }

    void setSistemaAmortizacion(MetodoAmortizacion sistemaAmortizacion) {
        this.sistemaAmortizacion = sistemaAmortizacion;
    }

    DestinoCredito getDestinoCredito() {
        return destinoCredito;
    }

    void setDestinoCredito(DestinoCredito destinoCredito) {
        this.destinoCredito = destinoCredito;
    }

    BigDecimal getIngresosMensuales() {
        return ingresosMensuales;
    }

    void setIngresosMensuales(BigDecimal ingresosMensuales) {
        this.ingresosMensuales = ingresosMensuales;
    }

    BigDecimal getGastosMensuales() {
        return gastosMensuales;
    }

    void setGastosMensuales(BigDecimal gastosMensuales) {
        this.gastosMensuales = gastosMensuales;
    }

    BigDecimal getTeaReferencial() {
        return teaReferencial;
    }

    void setTeaReferencial(BigDecimal teaReferencial) {
        this.teaReferencial = teaReferencial;
    }

    BigDecimal getTeaAsignada() {
        return teaAsignada;
    }

    void setTeaAsignada(BigDecimal teaAsignada) {
        this.teaAsignada = teaAsignada;
    }

    UUID getUuidDictamenRiesgo() {
        return uuidDictamenRiesgo;
    }

    void setUuidDictamenRiesgo(UUID uuidDictamenRiesgo) {
        this.uuidDictamenRiesgo = uuidDictamenRiesgo;
    }

    EstadoSolicitud getEstadoSolicitud() {
        return estadoSolicitud;
    }

    void setEstadoSolicitud(EstadoSolicitud estadoSolicitud) {
        this.estadoSolicitud = estadoSolicitud;
    }

    LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    BigDecimal getCuotaEvaluacionReferencial() {
        return cuotaEvaluacionReferencial;
    }

    void setCuotaEvaluacionReferencial(BigDecimal cuotaEvaluacionReferencial) {
        this.cuotaEvaluacionReferencial = cuotaEvaluacionReferencial;
    }

    BigDecimal getCuotaEvaluacionDefinitiva() {
        return cuotaEvaluacionDefinitiva;
    }

    void setCuotaEvaluacionDefinitiva(BigDecimal cuotaEvaluacionDefinitiva) {
        this.cuotaEvaluacionDefinitiva = cuotaEvaluacionDefinitiva;
    }

    Integer getIdAnalista() {
        return idAnalista;
    }

    void setIdAnalista(Integer idAnalista) {
        this.idAnalista = idAnalista;
    }

    String getMotivoRechazo() {
        return motivoRechazo;
    }

    void setMotivoRechazo(String motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    OffsetDateTime getFechaHoraRegistro() {
        return fechaHoraRegistro;
    }

    void setFechaHoraRegistro(OffsetDateTime fechaHoraRegistro) {
        this.fechaHoraRegistro = fechaHoraRegistro;
    }

    LocalDate getFechaResolucion() {
        return fechaResolucion;
    }

    void setFechaResolucion(LocalDate fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    Integer getVersion() {
        return version;
    }

    void setVersion(Integer version) {
        this.version = version;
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

    void registrarModificacion(String usuario) {
        this.usuarioModificacion = usuario;
        this.fechaModificacion = OffsetDateTime.now();
    }
}
