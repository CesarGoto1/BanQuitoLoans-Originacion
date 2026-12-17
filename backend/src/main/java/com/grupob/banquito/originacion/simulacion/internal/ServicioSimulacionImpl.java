package com.grupob.banquito.originacion.simulacion.internal;

import com.grupob.banquito.originacion.clientes.ServicioFechaNegocio;
import com.grupob.banquito.originacion.clientes.ServicioParametros;
import com.grupob.banquito.originacion.simulacion.CuotaSimulada;
import com.grupob.banquito.originacion.simulacion.LimitesCredito;
import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import com.grupob.banquito.originacion.simulacion.ServicioSimulacion;
import com.grupob.banquito.originacion.simulacion.SimulacionInvalidaException;
import com.grupob.banquito.originacion.simulacion.SimulacionPrestamo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
class ServicioSimulacionImpl implements ServicioSimulacion {

    private static final String MONTO_MINIMO = "PAR-01";
    private static final String MONTO_MAXIMO = "PAR-02";
    private static final String PLAZO_MINIMO = "PAR-03";
    private static final String PLAZO_MAXIMO = "PAR-04";
    private static final String TEA_REFERENCIAL = "PAR-06";
    private static final String FACTOR_SEGURO = "PAR-07";
    private static final String FACTOR_SOLCA = "PAR-08";
    private static final Locale ECUADOR = Locale.of("es", "EC");

    private final ServicioParametros parametros;
    private final ServicioFechaNegocio fechaNegocio;

    ServicioSimulacionImpl(ServicioParametros parametros, ServicioFechaNegocio fechaNegocio) {
        this.parametros = parametros;
        this.fechaNegocio = fechaNegocio;
    }

    @Override
    public LimitesCredito limites() {
        LocalDate fecha = fechaNegocio.actual();
        return limites(parametros.valores(List.of(MONTO_MINIMO, MONTO_MAXIMO, PLAZO_MINIMO, PLAZO_MAXIMO), fecha));
    }

    @Override
    public SimulacionPrestamo simular(BigDecimal monto, Integer plazoMeses, MetodoAmortizacion metodo) {
        LocalDate fecha = fechaNegocio.actual();
        Map<String, BigDecimal> valores = parametros.valores(List.of(MONTO_MINIMO, MONTO_MAXIMO, PLAZO_MINIMO,
                PLAZO_MAXIMO, TEA_REFERENCIAL, FACTOR_SEGURO, FACTOR_SOLCA), fecha);
        validarRangos(limites(valores), monto, plazoMeses);
        return construir(monto, plazoMeses, metodo, valores.get(TEA_REFERENCIAL), valores.get(FACTOR_SEGURO),
                valores.get(FACTOR_SOLCA), fecha);
    }

    @Override
    public SimulacionPrestamo simularConTea(BigDecimal monto, Integer plazoMeses, MetodoAmortizacion metodo,
                                            BigDecimal tea) {
        LocalDate fecha = fechaNegocio.actual();
        Map<String, BigDecimal> valores = parametros.valores(List.of(FACTOR_SEGURO, FACTOR_SOLCA), fecha);
        return construir(monto, plazoMeses, metodo, tea, valores.get(FACTOR_SEGURO), valores.get(FACTOR_SOLCA), fecha);
    }

    private LimitesCredito limites(Map<String, BigDecimal> valores) {
        return new LimitesCredito(valores.get(MONTO_MINIMO).setScale(2, RoundingMode.HALF_UP),
                valores.get(MONTO_MAXIMO).setScale(2, RoundingMode.HALF_UP),
                valores.get(PLAZO_MINIMO).intValue(),
                valores.get(PLAZO_MAXIMO).intValue());
    }

    private void validarRangos(LimitesCredito limites, BigDecimal monto, Integer plazoMeses) {
        if (monto.compareTo(limites.montoMinimo()) < 0 || monto.compareTo(limites.montoMaximo()) > 0) {
            throw new SimulacionInvalidaException("El monto debe estar entre USD " + dinero(limites.montoMinimo())
                    + " y USD " + dinero(limites.montoMaximo()) + ".");
        }
        if (plazoMeses < limites.plazoMinimoMeses() || plazoMeses > limites.plazoMaximoMeses()) {
            throw new SimulacionInvalidaException("El plazo debe estar entre " + limites.plazoMinimoMeses() + " y "
                    + limites.plazoMaximoMeses() + " meses.");
        }
    }

    private SimulacionPrestamo construir(BigDecimal monto, Integer plazoMeses, MetodoAmortizacion metodo,
                                         BigDecimal tea, BigDecimal factorSeguro, BigDecimal factorSolca,
                                         LocalDate fecha) {
        BigDecimal seguro = monto.multiply(factorSeguro).setScale(2, RoundingMode.HALF_UP);
        BigDecimal solca = monto.multiply(factorSolca).setScale(2, RoundingMode.HALF_UP);
        List<CuotaSimulada> cuotas = CalculadoraAmortizacion.calcular(monto, tea, plazoMeses, metodo, fecha).stream()
                .map(cuota -> new CuotaSimulada(cuota.numeroCuota(), cuota.fechaVencimiento(), cuota.capital(),
                        cuota.interes(), seguro, cuota.capital().add(cuota.interes()).add(seguro), cuota.saldoCapital()))
                .toList();
        BigDecimal interesTotal = cuotas.stream().map(CuotaSimulada::interes).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal seguroTotal = seguro.multiply(BigDecimal.valueOf(plazoMeses));
        BigDecimal tasaNominal = CalculadoraAmortizacion.tasaMensual(tea).multiply(BigDecimal.valueOf(12))
                .setScale(6, RoundingMode.HALF_UP);
        return new SimulacionPrestamo(monto, plazoMeses, metodo, tea, tasaNominal, seguro, solca, monto.subtract(solca),
                cuotas.getFirst().total(), cuotas.getLast().total(), interesTotal, seguroTotal,
                interesTotal.add(seguroTotal).add(solca), cuotas);
    }

    private String dinero(BigDecimal valor) {
        return String.format(ECUADOR, "%,.2f", valor);
    }
}
