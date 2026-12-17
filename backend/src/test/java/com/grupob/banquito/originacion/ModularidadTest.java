package com.grupob.banquito.originacion;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularidadTest {

    @Test
    void verificaLaEstructuraModular() {
        ApplicationModules.of(OriginacionApplication.class).verify();
    }
}
