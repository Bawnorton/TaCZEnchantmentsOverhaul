package com.bawnorton.tacz_eo.compat;

import com.bawnorton.tacz_eo.compat.jacaranda.JacarandaCompat;

import java.util.Optional;

public final class Compat {
    private JacarandaCompat jacarandaCompat;

    public Optional<JacarandaCompat> getJacarandaCompat() {
        if (ModQuery.isModAbsent("jacaranda")) return Optional.empty();
        if (jacarandaCompat == null) {
            jacarandaCompat = new JacarandaCompat();
        }
        return Optional.of(jacarandaCompat);
    }
}
