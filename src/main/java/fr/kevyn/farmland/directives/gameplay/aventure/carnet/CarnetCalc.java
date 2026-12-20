package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

import fr.kevyn.farmland.directives.infrastructure.JobType;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Calculs du carnet, sans Bukkit (testés par JUnit) : chances, tirage, pages complètes.
 */
public final class CarnetCalc {

    /** En moyenne, une trouvaille toutes les 120 actions de Mineur (environ 10 à 14 par heure). */
    static final double ACTIONS_PAR_TROUVAILLE = 120.0;

    /** Prime en $FB d'une page de métier complète (une seule fois par métier). */
    public static final int PRIME_PAGE = 5_000;

    private CarnetCalc() {
    }

    /** Poids d'une action : pêcher ou combattre est plus lent que miner, donc chaque action compte plus. */
    static int poids(JobType metier) {
        return switch (metier) {
            case MINEUR, FARMEUR -> 1;
            case AGRICULTEUR, TUEUR -> 3;
            case PECHEUR -> 7;
        };
    }

    /** Chance (0 à 0,5) de faire une trouvaille ; bonus 0.2 = +20 %. */
    static double chance(JobType metier, int actions, double bonus) {
        if (actions <= 0) return 0;
        return Math.min(0.5, (double) actions * poids(metier) * (1 + Math.max(0, bonus)) / ACTIONS_PAR_TROUVAILLE);
    }

    /**
     * Choisit une trouvaille du métier selon les raretés.
     *
     * @param minimum rareté minimale (COMMUNE pour un tirage normal)
     * @param tirage  nombre entre 0 (compris) et 1 (exclu)
     */
    static Trouvaille tirer(JobType metier, Rarete minimum, double tirage) {
        List<Trouvaille> liste = Trouvaille.de(metier).stream()
                .filter(t -> t.getRarete().compareTo(minimum) >= 0).toList();
        double total = 0;
        for (Trouvaille t : liste) total += poidsTirage(t);
        double reste = Math.max(0, tirage) * total;
        for (Trouvaille t : liste) {
            reste -= poidsTirage(t);
            if (reste < 0) return t;
        }
        return liste.getFirst();
    }

    /** Les trouvailles de même rareté d'un métier se partagent le poids de leur rareté. */
    private static double poidsTirage(Trouvaille t) {
        long memeRarete = Trouvaille.de(t.getMetier()).stream().filter(a -> a.getRarete() == t.getRarete()).count();
        return (double) t.getRarete().getPoids() / memeRarete;
    }

    static int decouvertes(Map<String, Integer> trouvailles, JobType metier) {
        int n = 0;
        for (Trouvaille t : Trouvaille.de(metier)) if (trouvailles.getOrDefault(t.name(), 0) > 0) n++;
        return n;
    }

    static int decouvertes(Map<String, Integer> trouvailles) {
        int n = 0;
        for (JobType job : JobType.values()) n += decouvertes(trouvailles, job);
        return n;
    }

    static boolean pageComplete(Map<String, Integer> trouvailles, JobType metier) {
        return decouvertes(trouvailles, metier) == Trouvaille.de(metier).size();
    }

    /** Vrai une seule fois par métier : la page est complète et n'avait pas encore été payée. */
    static boolean encaisserPage(Map<String, Integer> trouvailles, Set<String> pagesPayees, JobType metier) {
        return pageComplete(trouvailles, metier) && pagesPayees.add(metier.name());
    }
}
