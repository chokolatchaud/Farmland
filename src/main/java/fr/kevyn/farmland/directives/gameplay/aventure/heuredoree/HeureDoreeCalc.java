package fr.kevyn.farmland.directives.gameplay.aventure.heuredoree;

import fr.kevyn.farmland.directives.infrastructure.JobType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Calculs de l'heure dorée, sans Bukkit (testés par JUnit). */
final class HeureDoreeCalc {

    private HeureDoreeCalc() {
    }

    /** Double sans jamais déborder. */
    static int doubler(int base) {
        return (int) Math.min(Integer.MAX_VALUE, 2L * Math.max(0, base));
    }

    /** L'heure est venue et un joueur est là depuis assez longtemps (premierJoueur = 0 : serveur vide). */
    static boolean doitCommencer(long maintenant, long prochaine, long premierJoueur, long delaiArrivee) {
        return maintenant >= prochaine && premierJoueur > 0 && maintenant - premierJoueur >= delaiArrivee;
    }

    /** Un métier au hasard, jamais deux fois de suite le même. */
    static JobType tirer(JobType precedent, int tirage) {
        List<JobType> choix = new ArrayList<>(Arrays.asList(JobType.values()));
        choix.remove(precedent);
        return choix.get(Math.floorMod(tirage, choix.size()));
    }

    /** « 9:05 ». */
    static String temps(long ms) {
        long s = Math.max(0, ms) / 1000;
        return s / 60 + ":" + String.format("%02d", s % 60);
    }
}
