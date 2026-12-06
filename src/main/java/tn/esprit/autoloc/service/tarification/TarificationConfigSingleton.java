package tn.esprit.autoloc.service.tarification;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * Pattern Singleton (thread-safe) centralisant les barèmes globaux de tarification AutoLoc.
 */
@Getter
public final class TarificationConfigSingleton {

    private static volatile TarificationConfigSingleton instance;

    private final BigDecimal tarifEquipementParJour = new BigDecimal("10.00");
    private final BigDecimal tauxMajorationWeekend = new BigDecimal("1.15");
    private final BigDecimal tauxRemiseLongueDuree = new BigDecimal("0.85");
    private final long seuilLongueDureeJours = 7L;

    private TarificationConfigSingleton() {
    }

    public static TarificationConfigSingleton getInstance() {
        if (instance == null) {
            synchronized (TarificationConfigSingleton.class) {
                if (instance == null) {
                    instance = new TarificationConfigSingleton();
                }
            }
        }
        return instance;
    }
}
