package com.grupob.banquito.originacion.clientes.internal;

import com.grupob.banquito.originacion.clientes.DictamenRiesgo;
import com.grupob.banquito.originacion.clientes.ServicioParametros;
import com.grupob.banquito.originacion.clientes.ServicioRiesgo;
import com.grupob.banquito.originacion.clientes.SolicitudEvaluacion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("simulado")
class ServicioRiesgoSimulado implements ServicioRiesgo {

    private final ServicioParametros parametros;
    private final LocalDate fecha;

    ServicioRiesgoSimulado(ServicioParametros parametros, @Value("${originacion.simulado.fecha-negocio}") LocalDate fecha) {
        this.parametros = parametros;
        this.fecha = fecha;
    }

    @Override
    public DictamenRiesgo evaluar(SolicitudEvaluacion solicitud) {
        BigDecimal remanente = solicitud.ingresosMensuales().subtract(solicitud.gastosMensuales());
        if (remanente.signum() <= 0) {
            return new DictamenRiesgo(UUID.randomUUID(), "NO_APTO",
                    "Tus gastos mensuales son iguales o mayores que tus ingresos, por eso no podemos aprobar un crédito en este momento.", null);
        }
        BigDecimal limite = parametros.valor("PAR-09", fecha);
        BigDecimal maxima = remanente.multiply(limite).setScale(2, RoundingMode.DOWN);
        if (solicitud.cuotaProyectada().compareTo(maxima) > 0) {
            return new DictamenRiesgo(UUID.randomUUID(), "NO_APTO", "La cuota de USD "
                    + solicitud.cuotaProyectada().toPlainString() + " supera lo que puedes pagar cada mes (hasta USD "
                    + maxima.toPlainString() + ").", null);
        }
        return new DictamenRiesgo(UUID.randomUUID(), "APTO", "Capacidad de pago suficiente.", null);
    }
}
