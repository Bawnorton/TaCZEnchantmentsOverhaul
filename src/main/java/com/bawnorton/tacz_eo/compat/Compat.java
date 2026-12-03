package com.bawnorton.tacz_eo.compat;

import com.bawnorton.tacz_eo.compat.apotheosis_modern_ragnarok.ApotheosisModernRagnarokCompat;
import com.bawnorton.tacz_eo.compat.apothic_enchanting.ApothicEnchantingCompat;
import com.bawnorton.tacz_eo.compat.jacaranda.JacarandaCompat;

import java.util.Optional;

public final class Compat {
    private JacarandaCompat jacarandaCompat;
    private ApotheosisModernRagnarokCompat apotheosisModernRagnarokCompat;
    private ApothicEnchantingCompat apothicEnchantingCompat;

    public Optional<JacarandaCompat> getJacarandaCompat() {
        if (ModQuery.isModAbsent("jacaranda")) return Optional.empty();
        if (jacarandaCompat == null) {
            jacarandaCompat = new JacarandaCompat();
        }
        return Optional.of(jacarandaCompat);
    }

    public Optional<ApotheosisModernRagnarokCompat> getApotheosisModernRagnarokCompat() {
        if (ModQuery.isModAbsent("apotheosis_modern_ragnarok")) return Optional.empty();
        if (apotheosisModernRagnarokCompat == null) {
            apotheosisModernRagnarokCompat = new ApotheosisModernRagnarokCompat();
        }
        return Optional.of(apotheosisModernRagnarokCompat);
    }

    public Optional<ApothicEnchantingCompat> getApothicEnchantingCompat() {
        if (ModQuery.isModAbsent("apothic_enchanting")) return Optional.empty();
        if (apothicEnchantingCompat == null) {
            apothicEnchantingCompat = new ApothicEnchantingCompat();
        }
        return Optional.of(apothicEnchantingCompat);
    }
}
