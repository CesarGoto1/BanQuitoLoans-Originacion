package com.grupob.banquito.originacion.solicitud.internal;

import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Component
class RegistroEventos {

    static final String SOLICITUD_REGISTRADA = "SOLICITUD_REGISTRADA";
    static final String DICTAMEN_RIESGO = "DICTAMEN_RIESGO";
    static final String RIESGO_NO_DISPONIBLE = "RIESGO_NO_DISPONIBLE";
    static final String SOLICITUD_PENDIENTE = "SOLICITUD_PENDIENTE";
    static final String SOLICITUD_APROBADA = "SOLICITUD_APROBADA";
    static final String SOLICITUD_RECHAZADA = "SOLICITUD_RECHAZADA";
    static final String SOLICITUD_DESEMBOLSADA = "SOLICITUD_DESEMBOLSADA";

    record DictamenRegistrado(String dictamen, String motivo, String uuidDictamenRiesgo, Integer scoreBuro) {
    }

    private final EventoSolicitudRepository eventos;
    private final JsonMapper mapper = JsonMapper.builder().build();

    RegistroEventos(EventoSolicitudRepository eventos) {
        this.eventos = eventos;
    }

    void registrar(Integer idSolicitud, String tipo, Map<String, Object> datos, String usuario) {
        EventoSolicitud evento = new EventoSolicitud();
        OffsetDateTime ahora = OffsetDateTime.now();
        evento.setIdSolicitud(idSolicitud);
        evento.setTipo(tipo);
        evento.setDatos(recortar(mapper.writeValueAsString(datos)));
        evento.setOcurridoEn(ahora);
        evento.setUsuarioCreacion(usuario);
        evento.setFechaCreacion(ahora);
        eventos.save(evento);
    }

    void registrarDictamen(Integer idSolicitud, DictamenRiesgo dictamen, String usuario) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("uuidDictamenRiesgo", dictamen.uuidDictamenRiesgo().toString());
        datos.put("dictamen", dictamen.dictamen());
        datos.put("motivo", dictamen.motivo());
        datos.put("scoreBuro", dictamen.scoreBuro());
        registrar(idSolicitud, DICTAMEN_RIESGO, datos, usuario);
    }

    Optional<DictamenRegistrado> ultimoDictamen(Integer idSolicitud) {
        return eventos.findFirstByIdSolicitudAndTipoOrderByIdEventoSolicitudDesc(idSolicitud, DICTAMEN_RIESGO)
                .map(evento -> {
                    Map<String, Object> datos = mapper.readValue(evento.getDatos(), new TypeReference<>() {
                    });
                    return new DictamenRegistrado(texto(datos.get("dictamen")), texto(datos.get("motivo")),
                            texto(datos.get("uuidDictamenRiesgo")), entero(datos.get("scoreBuro")));
                });
    }

    private Integer entero(Object valor) {
        return valor instanceof Number numero ? numero.intValue() : null;
    }

    private String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }

    private String recortar(String json) {
        return json.length() <= 4000 ? json : json.substring(0, 4000);
    }
}
