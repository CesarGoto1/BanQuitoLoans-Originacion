package com.grupob.banquito.originacion.clientes;

import java.util.UUID;

public record DictamenRiesgo(UUID uuidDictamenRiesgo, String dictamen, String motivo, Integer scoreBuro) {

    public boolean esApto() {
        return "APTO".equals(dictamen);
    }

    public boolean esNoApto() {
        return "NO_APTO".equals(dictamen);
    }

    public boolean esRevisionManual() {
        return "REVISION_MANUAL".equals(dictamen);
    }

    public boolean esIndeterminado() {
        return "INDETERMINADO".equals(dictamen);
    }

    public boolean permiteAprobar() {
        return esApto() || esRevisionManual();
    }
}
