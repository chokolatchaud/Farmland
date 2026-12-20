package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToDoubleBiFunction;
import java.util.logging.Level;

/**
 * Carnet de trouvailles : en travaillant, on déniche parfois un objet rare de son métier.
 * Nouveau = une case du carnet ; déjà connu = une prime en $FB. Une page complète paie
 * une fois et débloque le compagnon du métier.
 */
public final class Carnet {

    private static boolean actif;
    /** Bonus de chance d'un joueur (donné par les compagnons). */
    private static ToDoubleBiFunction<UUID, JobType> bonus = (joueur, metier) -> 0;

    private Carnet() {
    }

    public static void activer() { actif = true; }

    public static boolean estActif() { return actif; }

    public static void setBonus(ToDoubleBiFunction<UUID, JobType> source) { bonus = source; }

    /** Le joueur vient de faire des actions de métier (ne lève jamais d'erreur : la récompense du métier passe avant). */
    public static void action(Player joueur, JobType metier, int actions) {
        if (!actif || joueur == null) return;
        try {
            double chance = CarnetCalc.chance(metier, actions, bonus.applyAsDouble(joueur.getUniqueId(), metier));
            ThreadLocalRandom hasard = ThreadLocalRandom.current();
            if (hasard.nextDouble() >= chance) return;
            donner(joueur, CarnetCalc.tirer(metier, Rarete.COMMUNE, hasard.nextDouble()));
        } catch (RuntimeException e) {
            Aventure.getPlugin().getLogger().log(Level.WARNING, "[Carnet] Erreur pendant une trouvaille de " + joueur.getName(), e);
        }
    }

    /** Trouvaille offerte (cadeau, commande), avec une rareté minimale garantie. */
    public static void offrir(Player joueur, JobType metier, Rarete minimum) {
        if (!actif) return;
        donner(joueur, CarnetCalc.tirer(metier, minimum, ThreadLocalRandom.current().nextDouble()));
    }

    public static boolean pageComplete(UUID joueur, JobType metier) {
        return CarnetCalc.pageComplete(Aventure.donnees(joueur).trouvailles, metier);
    }

    public static boolean carnetComplet(UUID joueur) {
        return CarnetCalc.decouvertes(Aventure.donnees(joueur).trouvailles) == Trouvaille.values().length;
    }

    /** Ajoute la trouvaille au carnet, l'annonce et verse ce qui est dû. */
    public static void donner(Player joueur, Trouvaille t) {
        if (PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId()) == null) return;
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        int nombre = d.trouvailles.merge(t.name(), 1, Integer::sum);
        Aventure.marquerModifie();
        Rarete r = t.getRarete();

        if (nombre == 1) {
            JournalEvenements.enregistrer("trouvaille", joueur.getName(), t.name() + " (nouvelle)");
            joueur.sendMessage("§e✦ Nouvelle trouvaille : " + t.nomColore() + " §7(" + r.getNom().toLowerCase() + ") §8— /carnet");
            joueur.sendTitle(" ", t.nomColore() + " §7ajouté au carnet", 5, 40, 10);
            joueur.playSound(joueur.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.6f);
        } else {
            int prime = Aventure.verser(joueur, r.getPrime(), "trouvaille", t.name() + " x" + nombre);
            joueur.sendMessage("§e✦ Trouvaille : " + t.nomColore() + " §7(déjà au carnet) §a+" + Glyphes.argent(prime, "§6"));
            joueur.playSound(joueur.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6f, 1.2f);
        }
        joueur.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, joueur.getLocation().add(0, 1.2, 0), 12, 0.5, 0.5, 0.5);

        if (r == Rarete.LEGENDAIRE) {
            joueur.playSound(joueur.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.0f);
            Bukkit.broadcastMessage("§6§l★ §e" + joueur.getName() + " §7a déniché une trouvaille légendaire : " + t.nomColore() + " §7!");
        }

        if (CarnetCalc.encaisserPage(d.trouvailles, d.pagesPayees, t.getMetier())) {
            String nom = Aventure.nom(t.getMetier());
            int prime = Aventure.verser(joueur, CarnetCalc.PRIME_PAGE, "carnet_page", nom + " complète");
            joueur.sendMessage("§6§l★ §ePage " + nom + " complète ! §a+" + Glyphes.argent(prime, "§6"));
            Bukkit.broadcastMessage(MessageColor.GOLD.apply("★ " + joueur.getName() + " a complété la page " + nom + " de son carnet !"));
        }
        if (nombre == 1) Aventure.sauvegarderPlusTard();
    }
}
