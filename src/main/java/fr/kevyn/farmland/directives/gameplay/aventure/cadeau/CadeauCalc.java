package fr.kevyn.farmland.directives.gameplay.aventure.cadeau;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Série de cadeaux du jour, sans Bukkit (testée par JUnit) : 7 jours, puis on recommence. */
public final class CadeauCalc {

    /** $FB de chaque jour de la série. */
    static final int[] MONTANTS = {100, 150, 200, 250, 300, 400, 1_000};

    private CadeauCalc() {
    }

    /** Vrai si le cadeau d'aujourd'hui n'a pas encore été pris. */
    static boolean disponible(String dernier, LocalDate jour) {
        LocalDate d = lire(dernier);
        return d == null || d.isBefore(jour);
    }

    /** Jour de la série (1 à 7) du cadeau disponible : suite de la série, ou 1 si un jour a été manqué. */
    static int jourSuivant(String dernier, int serie, LocalDate jour) {
        LocalDate d = lire(dernier);
        if (d == null || !d.plusDays(1).equals(jour) || serie < 1 || serie >= MONTANTS.length) return 1;
        return serie + 1;
    }

    /** Une trouvaille est offerte le 4e jour (commune ou mieux) et le 7e (rare ou mieux). */
    static boolean avecTrouvaille(int jourSerie) {
        return jourSerie == 4 || jourSerie == 7;
    }

    private static LocalDate lire(String date) {
        if (date == null) return null;
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
