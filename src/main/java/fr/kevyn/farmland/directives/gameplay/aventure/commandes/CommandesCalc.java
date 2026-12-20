package fr.kevyn.farmland.directives.gameplay.aventure.commandes;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.marché.calcul.MarketCalc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Commandes des villageois, sans Bukkit (testées par JUnit) : 3 par joueur et par jour,
 * sur 3 métiers différents. Elles paient mieux que le prix de base et ne font pas baisser le marché.
 */
public final class CommandesCalc {

    public static final int NOMBRE = 3;

    /** Valeur des jetons au prix de base, et bonus en % par-dessus. */
    public enum Taille {
        PETITE("Petite", "§a", 1_000, 20),
        MOYENNE("Moyenne", "§e", 2_500, 30),
        GRANDE("Grande", "§c", 6_000, 40);

        final String nom;
        final String couleur;
        final int valeur;
        final int bonus;

        Taille(String nom, String couleur, int valeur, int bonus) {
            this.nom = nom;
            this.couleur = couleur;
            this.valeur = valeur;
            this.bonus = bonus;
        }
    }

    public record Commande(Taille taille, JobType metier, int quantite, int prix, String villageois, String phrase) { }

    private static final String[] VILLAGEOIS = {"Mamie Odette", "Gaston le forgeron", "Lila", "Capitaine Brume",
            "Barnabé", "Sœur Margot", "Le vieux Théo", "Pip l'apprenti"};

    private static final String[] PHRASES = {"« Ne traîne pas en route ! »", "« Tu me sauves la journée. »",
            "« Le marché ? Trop bruyant pour moi. »", "« Je paie bien, promis. »", "« C'est pour une surprise. »",
            "« J'en ai promis à toute la famille. »"};

    private CommandesCalc() {
    }

    /** Toujours le même résultat pour le même joueur et le même jour. */
    public static List<Commande> tirer(UUID joueur, LocalDate jour) {
        long graine = joueur.getLeastSignificantBits() ^ Long.rotateLeft(joueur.getMostSignificantBits(), 29)
                ^ (jour.toEpochDay() * 0xC2B2AE3D27D4EB4FL);
        Random hasard = new Random(graine);
        List<JobType> metiers = new ArrayList<>(Arrays.asList(JobType.values()));
        Collections.shuffle(metiers, hasard);
        List<String> noms = new ArrayList<>(Arrays.asList(VILLAGEOIS));
        Collections.shuffle(noms, hasard);
        List<String> phrases = new ArrayList<>(Arrays.asList(PHRASES));
        Collections.shuffle(phrases, hasard);
        List<Commande> liste = new ArrayList<>(NOMBRE);
        for (int i = 0; i < NOMBRE; i++) {
            Taille t = Taille.values()[i];
            JobType job = metiers.get(i);
            int quantite = quantite(t, job);
            liste.add(new Commande(t, job, quantite, prix(t, job, quantite), noms.get(i), phrases.get(i)));
        }
        return List.copyOf(liste);
    }

    /** Nombre de jetons, arrondi à 5 au-dessus. */
    static int quantite(Taille t, JobType job) {
        int base = MarketCalc.getPrixDeBase(Aventure.metierMarche(job));
        return (int) (Math.ceil(t.valeur / (double) base / 5) * 5);
    }

    /** Prix payé : prix de base + bonus, arrondi à 10 au-dessous. */
    static int prix(Taille t, JobType job, int quantite) {
        long brut = (long) quantite * MarketCalc.getPrixDeBase(Aventure.metierMarche(job)) * (100 + t.bonus) / 100;
        return (int) (brut / 10 * 10);
    }
}
