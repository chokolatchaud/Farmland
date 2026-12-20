package fr.kevyn.farmland.directives.gameplay.aventure.heuredoree;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Heure dorée : pendant quelques minutes, un métier tiré au sort rapporte deux fois plus de jetons.
 * Elle attend qu'au moins un joueur soit connecté : elle n'est jamais perdue sur un serveur vide.
 */
public final class HeureDoree {

    private static final long DELAI_ARRIVEE = 60_000L; // 1 min après l'arrivée du premier joueur

    private static boolean actif;
    private static JobType metier;      // null = pas d'heure dorée en cours
    private static JobType precedent;
    private static long fin;
    private static long prochaine;
    private static long premierJoueur;  // 0 = serveur vide
    private static BossBar barre;

    private HeureDoree() {
    }

    public static void activer() {
        actif = true;
        prochaine = System.currentTimeMillis() + intervalle();
        Bukkit.getScheduler().runTaskTimer(Aventure.getPlugin(), HeureDoree::seconde, 20L, 20L);
    }

    private static long reglage(String nom, int defaut) {
        return Math.max(1, Aventure.getPlugin().getConfig().getInt("aventure.heure-doree-" + nom, defaut)) * 60_000L;
    }

    private static long intervalle() { return reglage("intervalle-minutes", 45); }

    private static long duree() { return reglage("duree-minutes", 10); }

    public static boolean estActif() { return actif; }

    public static JobType enCours() { return metier; }

    /** Jetons à donner pour ce métier : doublés pendant son heure dorée. */
    public static int jetons(JobType job, int base) {
        return job == metier ? HeureDoreeCalc.doubler(base) : base;
    }

    private static void seconde() {
        long maintenant = System.currentTimeMillis();
        if (Bukkit.getOnlinePlayers().isEmpty()) premierJoueur = 0;
        else if (premierJoueur == 0) premierJoueur = maintenant;

        if (metier != null) {
            if (maintenant >= fin) terminer();
            else afficher(maintenant);
        } else if (HeureDoreeCalc.doitCommencer(maintenant, prochaine, premierJoueur, DELAI_ARRIVEE)) {
            commencer(HeureDoreeCalc.tirer(precedent, ThreadLocalRandom.current().nextInt(1_000)));
        }
    }

    public static void commencer(JobType job) {
        if (metier != null) terminer();
        long maintenant = System.currentTimeMillis();
        metier = job;
        precedent = job;
        fin = maintenant + duree();
        barre = Bukkit.createBossBar("", BarColor.YELLOW, BarStyle.SEGMENTED_10);
        afficher(maintenant);
        JournalEvenements.enregistrer("heure_doree", "serveur", job.name());
        Bukkit.broadcastMessage("§6§l☀ HEURE DORÉE §e: jetons du métier " + nomIcone(job) + " §edoublés pendant " + duree() / 60_000 + " minutes !");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle("§6☀ Heure dorée", "§eJetons §f" + Aventure.nom(job) + " §ex2", 10, 50, 15);
            p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 1f, 1.2f);
        }
    }

    /** Arrête l'heure dorée en cours et programme la suivante. */
    public static void terminer() {
        if (metier == null) return;
        Bukkit.broadcastMessage("§7☀ L'heure dorée du métier " + nomIcone(metier) + " §7est terminée. Prochaine dans " + intervalle() / 60_000 + " minutes.");
        metier = null;
        prochaine = System.currentTimeMillis() + intervalle();
        barre.removeAll();
        barre = null;
    }

    /** À l'arrêt du serveur. */
    public static void arreter() {
        metier = null;
        if (barre != null) barre.removeAll();
        barre = null;
    }

    private static void afficher(long maintenant) {
        long reste = Math.max(0, fin - maintenant);
        barre.setTitle("§6☀ Heure dorée §7— jetons " + nomIcone(metier) + " §6x2 §7— §f" + HeureDoreeCalc.temps(reste));
        barre.setProgress(Math.max(0, Math.min(1, (double) reste / duree())));
        for (Player p : Bukkit.getOnlinePlayers()) barre.addPlayer(p); // sans effet s'il la voit déjà
    }

    private static String nomIcone(JobType job) {
        return "§f" + Glyphes.metier(job) + " " + Aventure.nom(job);
    }

    /** Phrase de /heuredoree. */
    public static String etat() {
        long maintenant = System.currentTimeMillis();
        if (metier != null) {
            return "§6☀ Heure dorée en cours : jetons " + nomIcone(metier) + " §6x2 §7pendant encore §f" + HeureDoreeCalc.temps(fin - maintenant);
        }
        return "§7☀ Prochaine heure dorée dans §f" + HeureDoreeCalc.temps(Math.max(0, prochaine - maintenant)) + "§7.";
    }
}
