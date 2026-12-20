package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.ClientePasivos;
import com.grupob.banquito.originacion.clientes.ServicioNoDisponibleException;
import com.grupob.banquito.originacion.clientes.ServicioPasivos;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
class ServicioPasivosRest implements ServicioPasivos {

    private final RestClient cliente;

    ServicioPasivosRest(@Value("${originacion.pasivos.url}") String url) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(3));
        fabrica.setReadTimeout(Duration.ofSeconds(10));
        this.cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica)
                .defaultHeader("X-Identificacion", "originacion")
                .defaultHeader("X-Rol", "ANALISTA")
                .build();
    }

    @Override
    public Optional<ClientePasivos> buscarPorCedula(String cedula) {
        return consultar("/api/v1/pasivos/clientes/{cedula}", cedula);
    }

    @Override
    public Optional<ClientePasivos> buscarPorId(Integer idCliente) {
        return consultar("/api/v1/pasivos/clientes?idCliente={idCliente}", idCliente);
    }

    private Optional<ClientePasivos> consultar(String ruta, Object variable) {
        try {
            RespuestaCliente respuesta = cliente.get().uri(ruta, variable).retrieve().body(RespuestaCliente.class);
            return Optional.ofNullable(respuesta).map(encontrado -> new ClientePasivos(encontrado.idCliente(),
                    encontrado.cedulaCliente(), encontrado.nombresCliente(), encontrado.apellidosCliente()));
        } catch (HttpClientErrorException excepcion) {
            if (excepcion.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw new ServicioNoDisponibleException("Pasivos", excepcion);
        } catch (RestClientException excepcion) {
            throw new ServicioNoDisponibleException("Pasivos", excepcion);
        }
    }

    private record RespuestaCliente(Integer idCliente, String cedulaCliente, String nombresCliente,
                                    String apellidosCliente, String estado) {
    }
}
