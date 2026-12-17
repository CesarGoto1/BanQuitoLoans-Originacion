package com.grupob.banquito.originacion.simulacion.internal;

import com.grupob.banquito.originacion.simulacion.MetodoAmortizacion;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class CalculadoraAmortizacion {

    record Cuota(Integer numeroCuota, LocalDate fechaVencimiento, BigDecimal capital, BigDecimal interes,
                 BigDecimal saldoCapital) {
    }

    private static final MathContext PRECISION = new MathContext(34, RoundingMode.HALF_UP);
    private static final BigDecimal MESES_POR_ANIO = BigDecimal.valueOf(12);
    private static final BigDecimal TOLERANCIA = new BigDecimal("1E-30");
    private static final int MAXIMO_ITERACIONES = 100;

    private CalculadoraAmortizacion() {
    }

    static List<Cuota> calcular(BigDecimal monto, BigDecimal tea, Integer plazoMeses, MetodoAmortizacion metodo,
                                LocalDate fechaDesembolso) {
        BigDecimal tasaMensual = tasaMensual(tea);
        BigDecimal cuotaFrancesa = cuotaFrancesa(monto, tasaMensual, plazoMeses);
        BigDecimal capitalAleman = monto.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        List<Cuota> cuotas = new ArrayList<>();
        BigDecimal saldo = monto;
        for (int numero = 1; numero <= plazoMeses; numero++) {
            BigDecimal interes = saldo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capital;
            if (numero == plazoMeses) {
                capital = saldo;
            } else if (metodo == MetodoAmortizacion.FRANCES) {
                capital = cuotaFrancesa.subtract(interes).min(saldo);
            } else {
                capital = capitalAleman.min(saldo);
            }
            saldo = saldo.subtract(capital);
            cuotas.add(new Cuota(numero, fechaDesembolso.plusMonths(numero), capital, interes, saldo));
        }
        return cuotas;
    }

    static BigDecimal tasaMensual(BigDecimal tea) {
        BigDecimal factorAnual = BigDecimal.ONE.add(tea);
        BigDecimal raiz = BigDecimal.ONE;
        for (int iteracion = 0; iteracion < MAXIMO_ITERACIONES; iteracion++) {
            BigDecimal siguiente = raiz.multiply(BigDecimal.valueOf(11))
                    .add(factorAnual.divide(raiz.pow(11, PRECISION), PRECISION))
                    .divide(MESES_POR_ANIO, PRECISION);
            if (siguiente.subtract(raiz).abs().compareTo(TOLERANCIA) <= 0) {
                return siguiente.subtract(BigDecimal.ONE);
            }
            raiz = siguiente;
        }
        throw new IllegalStateException("No se pudo calcular la tasa mensual.");
    }

    private static BigDecimal cuotaFrancesa(BigDecimal monto, BigDecimal tasaMensual, Integer plazoMeses) {
        if (tasaMensual.signum() == 0) {
            return monto.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(tasaMensual).pow(plazoMeses, PRECISION);
        return monto.multiply(tasaMensual).multiply(factor)
                .divide(factor.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
    }
}
