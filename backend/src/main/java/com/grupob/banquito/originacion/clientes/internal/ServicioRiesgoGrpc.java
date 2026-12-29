package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.evaluacionriesgo.grpc.EvaluacionRiesgoGrpc;
import com.grupob.banquito.evaluacionriesgo.grpc.PeticionEvaluacion;
import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.clientes.SolicitudEvaluacion;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@Profile("!simulado")
class ServicioRiesgoGrpc implements ServicioRiesgo {

    private static final Metadata.Key<String> CABECERA_IDENTIFICACION = Metadata.Key.of("x-identificacion", Metadata.ASCII_STRING_MARSHALLER);
    private static final Metadata.Key<String> CABECERA_ROL = Metadata.Key.of("x-rol", Metadata.ASCII_STRING_MARSHALLER);

    private final EvaluacionRiesgoGrpc.EvaluacionRiesgoBlockingStub stub;
    private final long plazoSegundos;

    ServicioRiesgoGrpc(GrpcChannelFactory canales,
                       @Value("${originacion.grpc.plazo-riesgo-segundos}") long plazoSegundos) {
        Metadata cabeceras = new Metadata();
        cabeceras.put(CABECERA_IDENTIFICACION, "originacion");
        cabeceras.put(CABECERA_ROL, "ANALISTA");
        this.stub = EvaluacionRiesgoGrpc.newBlockingStub(canales.createChannel("riesgo"))
                .withInterceptors(MetadataUtils.newAttachHeadersInterceptor(cabeceras));
        this.plazoSegundos = plazoSegundos;
    }

    @Override
    public DictamenRiesgo evaluar(SolicitudEvaluacion solicitud) {
        try {
            var respuesta = stub.withDeadlineAfter(plazoSegundos, TimeUnit.SECONDS).evaluar(PeticionEvaluacion.newBuilder()
                    .setIdSolicitud(solicitud.idSolicitud())
                    .setIdCliente(solicitud.idCliente())
                    .setCedulaCliente(solicitud.cedulaCliente())
                    .setMonto(decimal(solicitud.monto()))
                    .setPlazoMeses(solicitud.plazoMeses())
                    .setCuotaProyectada(decimal(solicitud.cuotaProyectada()))
                    .setTeaAplicada(decimal(solicitud.teaAplicada()))
                    .setIngresosMensuales(decimal(solicitud.ingresosMensuales()))
                    .setGastosMensuales(decimal(solicitud.gastosMensuales()))
                    .setFechaCorte(solicitud.fechaCorte().toString())
                    .build());
            return new DictamenRiesgo(UUID.fromString(respuesta.getUuidDictamen()), respuesta.getDictamen(), respuesta.getMotivo(),
                    respuesta.hasScoreBuro() ? respuesta.getScoreBuro() : null);
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Evaluación de Riesgo", excepcion);
        }
    }

    private String decimal(BigDecimal valor) {
        BigDecimal ajustado = valor.scale() > 4 ? valor.setScale(4, RoundingMode.HALF_UP) : valor;
        return ajustado.stripTrailingZeros().toPlainString();
    }
}
