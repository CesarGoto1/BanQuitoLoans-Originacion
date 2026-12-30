package com.grupob.banquito.originacion.publicacion.internal;

import com.grupob.banquito.originacion.solicitud.ConsultaSolicitudes;
import com.grupob.banquito.originacion.solicitud.DatosSolicitudAprobada;
import com.grupob.banquito.originacion.solicitud.DesembolsoSolicitudes;
import com.grupob.banquito.originacion.solicitud.ResultadoDesembolsoSolicitud;
import com.grupob.banquito.originacion.grpc.OriginacionGrpcGrpc;
import com.grupob.banquito.originacion.grpc.PeticionListarSolicitudesAprobadas;
import com.grupob.banquito.originacion.grpc.PeticionObtenerSolicitudAprobada;
import com.grupob.banquito.originacion.grpc.PeticionRegistrarDesembolso;
import com.grupob.banquito.originacion.grpc.RespuestaListarSolicitudesAprobadas;
import com.grupob.banquito.originacion.grpc.RespuestaObtenerSolicitudAprobada;
import com.grupob.banquito.originacion.grpc.RespuestaRegistrarDesembolso;
import com.grupob.banquito.originacion.grpc.SolicitudAprobada;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class OriginacionGrpcController extends OriginacionGrpcGrpc.OriginacionGrpcImplBase {

    private static final int TAMANO_MAXIMO = 50;

    private static final String ESTADO_DESEMBOLSADA = "DESEMBOLSADA";

    private final ConsultaSolicitudes consultaSolicitudes;
    private final DesembolsoSolicitudes desembolsoSolicitudes;

    public OriginacionGrpcController(ConsultaSolicitudes consultaSolicitudes, DesembolsoSolicitudes desembolsoSolicitudes) {
        this.consultaSolicitudes = consultaSolicitudes;
        this.desembolsoSolicitudes = desembolsoSolicitudes;
    }

    @Override
    public void registrarDesembolso(PeticionRegistrarDesembolso peticion,
                                    StreamObserver<RespuestaRegistrarDesembolso> observador) {
        ResultadoDesembolsoSolicitud resultado = desembolsoSolicitudes.registrarDesembolso(peticion.getIdSolicitud(),
                peticion.getNumeroOperacion(), peticion.getUsuario());
        switch (resultado) {
            case NO_EXISTE -> observador.onError(Status.NOT_FOUND
                    .withDescription("No existe la solicitud " + peticion.getIdSolicitud() + ".").asRuntimeException());
            case NO_APROBADA -> observador.onError(Status.FAILED_PRECONDITION
                    .withDescription("La solicitud " + peticion.getIdSolicitud() + " no está aprobada.").asRuntimeException());
            default -> {
                observador.onNext(RespuestaRegistrarDesembolso.newBuilder()
                        .setIdSolicitud(peticion.getIdSolicitud())
                        .setEstadoSolicitud(ESTADO_DESEMBOLSADA)
                        .setRepetido(resultado == ResultadoDesembolsoSolicitud.REPETIDO)
                        .build());
                observador.onCompleted();
            }
        }
    }

    @Override
    public void obtenerSolicitudAprobada(PeticionObtenerSolicitudAprobada peticion,
                                         StreamObserver<RespuestaObtenerSolicitudAprobada> observador) {
        consultaSolicitudes.obtenerAprobada(peticion.getIdSolicitud()).ifPresentOrElse(
                solicitud -> {
                    observador.onNext(RespuestaObtenerSolicitudAprobada.newBuilder()
                            .setSolicitud(aMensaje(solicitud)).build());
                    observador.onCompleted();
                },
                () -> observador.onError(Status.NOT_FOUND
                        .withDescription("No existe una solicitud aprobada con id " + peticion.getIdSolicitud() + ".")
                        .asRuntimeException()));
    }

    @Override
    public void listarSolicitudesAprobadas(PeticionListarSolicitudesAprobadas peticion,
                                           StreamObserver<RespuestaListarSolicitudesAprobadas> observador) {
        int pagina = Math.max(peticion.getPagina(), 0);
        int tamano = peticion.getTamano() <= 0 ? 10 : Math.min(peticion.getTamano(), TAMANO_MAXIMO);
        Page<DatosSolicitudAprobada> resultado = consultaSolicitudes.listarAprobadas(
                PageRequest.of(pagina, tamano, Sort.by("fechaResolucion", "idSolicitud")));
        RespuestaListarSolicitudesAprobadas.Builder respuesta = RespuestaListarSolicitudesAprobadas.newBuilder()
                .setTotal(resultado.getTotalElements());
        resultado.forEach(solicitud -> respuesta.addSolicitudes(aMensaje(solicitud)));
        observador.onNext(respuesta.build());
        observador.onCompleted();
    }

    private SolicitudAprobada aMensaje(DatosSolicitudAprobada solicitud) {
        return SolicitudAprobada.newBuilder()
                .setIdSolicitud(solicitud.idSolicitud())
                .setIdCliente(solicitud.idCliente())
                .setCedulaCliente(solicitud.cedulaCliente())
                .setMontoAprobado(solicitud.montoAprobado().toPlainString())
                .setPlazoMeses(solicitud.plazoMeses())
                .setSistemaAmortizacion(solicitud.sistemaAmortizacion().name())
                .setTeaAsignada(solicitud.teaAsignada().toPlainString())
                .setUuidDecision(texto(solicitud.uuidDecision()))
                .setUuidDictamenRiesgo(texto(solicitud.uuidDictamenRiesgo()))
                .setFechaResolucion(texto(solicitud.fechaResolucion()))
                .setCuotaEvaluacionDefinitiva(texto(solicitud.cuotaEvaluacionDefinitiva()))
                .setDestinoCredito(solicitud.destinoCredito())
                .build();
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}
