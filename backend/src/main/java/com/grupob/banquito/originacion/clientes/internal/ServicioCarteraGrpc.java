package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.ServicioCartera;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.gestioncartera.grpc.GestionCarteraGrpcGrpc;
import com.grupob.banquito.gestioncartera.grpc.PeticionConsultarMoraCliente;
import io.grpc.StatusRuntimeException;
import org.springframework.context.annotation.Profile;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.stereotype.Service;

@Service
@Profile("!simulado")
class ServicioCarteraGrpc implements ServicioCartera {

    private final GestionCarteraGrpcGrpc.GestionCarteraGrpcBlockingStub stub;
    private final PlazoGrpc plazo;

    ServicioCarteraGrpc(GrpcChannelFactory canales, PlazoGrpc plazo) {
        this.stub = GestionCarteraGrpcGrpc.newBlockingStub(canales.createChannel("cartera"));
        this.plazo = plazo;
    }

    @Override
    public boolean clienteConMora(String cedulaCliente) {
        try {
            return plazo.aplicar(stub).consultarMoraCliente(PeticionConsultarMoraCliente.newBuilder()
                    .setCedulaCliente(cedulaCliente).build()).getTieneMora();
        } catch (StatusRuntimeException excepcion) {
            throw new ServicioNoDisponibleException("Gestión de Cartera", excepcion);
        }
    }
}
