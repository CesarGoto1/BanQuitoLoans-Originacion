package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.clientes.SolicitudEvaluacion;
import com.grupob.banquito.riesgo.grpc.PeticionEvaluarSolicitud;
import com.grupob.banquito.riesgo.grpc.RiesgoGrpcGrpc;
import io.grpc.StatusRuntimeException;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@Profile("!simulado")
class ServicioRiesgoGrpc implements ServicioRiesgo {

    private final RiesgoGrpcGrpc.RiesgoGrpcBlockingStub stub;
    private final PlazoGrpc plazo;

    ServicioRiesgoGrpc(GrpcChannelFactory canales, PlazoGrpc plazo) {
        this.stub = RiesgoGrpcGrpc.newBlockingStub(canales.createChannel("riesgo"));
        this.plazo = plazo;
    }

    @Override
    public DictamenRiesgo evaluar(SolicitudEvaluacion solicitud) {
        try {
            var respuesta = plazo.aplicar(stub).evaluarSolicitud(PeticionEvaluarSolicitud.newBuilder()
                    .setIdSolicitud(solicitud.idSolicitud())
                    .setCedulaCliente(solicitud.cedulaCliente())
                    .setMonto(solicitud.monto().toPlainString())
                    .setPlazoMeses(solicitud.plazoMeses())
                    .setCuotaProyectada(solicitud.cuotaProyectada().toPlainString())
                    .setTeaAplicada(solicitud.teaAplicada().toPlainString())
                    .setIngresosMensuales(solicitud.ingresosMensuales().toPlainString())
                    .setGastosMensuales(solicitud.gastosMensuales().toPlainString())
                    .build());
            return new DictamenRiesgo(UUID.fromString(respuesta.getUuidDictamenRiesgo()), respuesta.getDictamen(),
                    respuesta.getMotivo());
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Evaluación de Riesgo", excepcion);
        }
    }
}
