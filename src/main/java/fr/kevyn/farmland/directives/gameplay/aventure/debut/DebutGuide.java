package fr.kevyn.farmland.directives.gameplay.aventure.debut;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.gameplay.menus.Outils;
import fr.kevyn.farmland.directives.gameplay.objet.ObjetsJoueur;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Début de partie guidé : 5 petites étapes pour un nouveau joueur, affichées dans une barre en haut
 * de l'écran. Il ne démarre que pour un joueur créé pendant que cette nouveauté est active :
 * les anciens joueurs ne voient rien. Chaque récompense est versée une seule fois.
 */
public final class DebutGuide implements Listener {

    private static final long DELAI_ARRIVEE = 20L * 6; // le plot d'un nouveau joueur est créé 2 s après son arrivée

    private static boolean actif;
    private static final Map<UUID, BossBar> barres = new HashMap<>();

    public static void activer() {
        actif = true;
        // Toutes les secondes : seulement les joueurs connectés qui suivent le parcours.
        Bukkit.getScheduler().runTaskTimer(Aventure.getPlugin(), () -> {
            for (UUID id : new ArrayList<>(barres.keySet())) verifier(Bukkit.getPlayer(id));
        }, 20L, 20L);
    }

    /** À l'arrêt du serveur. */
    public static void arreter() {
        actif = false;
        for (BossBar barre : barres.values()) barre.removeAll();
        barres.clear();
    }

    // ===== Début et fin =====

    /** Nouveau joueur : prépare son parcours (sans effet s'il l'a déjà commencé ou fini). */
    public static void nouveauJoueur(Player joueur) {
        if (!actif || Aventure.donnees(joueur.getUniqueId()).debutEtape != null) return;
        preparer(joueur, 0);
    }

    /** Relance le parcours depuis le début, récompenses comprises (admin, pour tester). */
    public static boolean recommencer(Player joueur) {
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (!actif || ps == null) return false;
        preparer(joueur, ps.getUpgrade());
        afficher(joueur);
        return true;
    }

    private static void preparer(Player joueur, int agrandissementsAvant) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        d.debutEtape = 0;
        d.debutJetons = 0;
        d.debutVendu = false;
        d.debutAgrandissements = agrandissementsAvant;
        Aventure.sauvegarderPlusTard();
    }

    /** /guide passer : arrête le parcours, sans récompense. Vrai s'il était en cours. */
    public static boolean passer(Player joueur) {
        if (!enCours(joueur)) return false;
        JournalEvenements.enregistrer("debut_passe", joueur.getName(), "étape " + etape(joueur).name());
        Aventure.donnees(joueur.getUniqueId()).debutEtape = EtapeDebut.values().length;
        Aventure.sauvegarderPlusTard();
        retirerBarre(joueur.getUniqueId());
        return true;
    }

    public static boolean enCours(Player joueur) { return etape(joueur) != null; }

    /** Étape en cours, ou null. */
    public static EtapeDebut etape(Player joueur) {
        return actif ? EtapeDebut.numero(Aventure.donnees(joueur.getUniqueId()).debutEtape) : null;
    }

    // ===== Actions du joueur =====

    public static void jetonsGagnes(Player joueur, int jetons) {
        if (jetons <= 0 || etape(joueur) != EtapeDebut.JETONS) return;
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        d.debutJetons = Math.min(EtapeDebut.JETONS_A_GAGNER, d.debutJetons + Math.min(jetons, EtapeDebut.JETONS_A_GAGNER));
        Aventure.marquerModifie();
    }

    public static void venteFaite(Player joueur) {
        if (etape(joueur) != EtapeDebut.VENDRE) return;
        Aventure.donnees(joueur.getUniqueId()).debutVendu = true;
        Aventure.marquerModifie();
    }

    // ===== Avancement =====

    private static void verifier(Player joueur) {
        if (joueur == null) return;
        try {
            EtapeDebut etape = etape(joueur);
            PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
            if (etape == null) retirerBarre(joueur.getUniqueId());
            else if (ps != null && etape.reussie(situation(joueur, ps))) terminer(joueur, etape);
            else dessinerBarre(joueur, etape);
        } catch (RuntimeException e) {
            retirerBarre(joueur.getUniqueId()); // une seule erreur dans les logs, pas une par seconde
            Aventure.getPlugin().getLogger().log(Level.WARNING, "[Début] Parcours de " + joueur.getName() + " interrompu jusqu'à sa reconnexion", e);
        }
    }

    private static EtapeDebut.Situation situation(Player joueur, PlayerServer ps) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        boolean surSonPlot = ps.getPlotdata() != null && joueur.getWorld().getName().equals(ps.getPlotdata().getNameWorld());
        boolean aUnOutil = false;
        for (Material m : List.of(Material.FISHING_ROD, Material.NETHERITE_PICKAXE, Material.NETHERITE_HOE,
                Material.NETHERITE_AXE, Material.NETHERITE_SWORD)) {
            aUnOutil |= Outils.possedeOutil(joueur, m);
        }
        return new EtapeDebut.Situation(surSonPlot, aUnOutil, d.debutJetons, d.debutVendu, ps.getUpgrade() - d.debutAgrandissements);
    }

    private static void terminer(Player joueur, EtapeDebut etape) {
        // L'étape est validée AVANT le versement : elle ne peut pas être payée deux fois.
        Aventure.donnees(joueur.getUniqueId()).debutEtape = etape.ordinal() + 1;
        int verse = Aventure.verser(joueur, etape.getRecompense(), "debut", "étape " + etape.name());
        Aventure.sauvegarderPlusTard();

        joueur.sendMessage("§a✔ " + etape.getTitre() + " §a+" + Glyphes.argent(verse, "§6"));
        joueur.playSound(joueur.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.4f);
        if (enCours(joueur)) {
            if (etape(joueur) == EtapeDebut.JETONS) preparerPeche(joueur);
            afficher(joueur);
            return;
        }
        retirerBarre(joueur.getUniqueId());
        joueur.sendTitle("§6✦ Tu es prêt !", "§eLe reste est dans ton guide", 10, 60, 20);
        joueur.sendMessage(Component.text("★ Début de partie terminé ! ", NamedTextColor.GOLD)
                .append(Component.text("Missions, carnet, compagnons, cadeau du jour : ", NamedTextColor.YELLOW))
                .append(Component.text("clique ici pour ouvrir ton guide", NamedTextColor.WHITE))
                .clickEvent(ClickEvent.runCommand("/guide")));
    }

    /** Sur un nouveau plot, l'eau est interdite : sans elle, impossible de pêcher (ni de miner). */
    private static void preparerPeche(Player joueur) {
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (ps != null && ps.getPlotdata() != null && ps.getPlotdata().getwaterlava()) { // vrai = interdit
            ps.getPlotdata().setwaterlava(false);
            JournalEvenements.enregistrer("plot_config", joueur.getName(), "eau/lave autorisée (début guidé)");
            joueur.sendMessage("§b✔ L'eau et la lave sont maintenant autorisées sur ton plot §7(réglage : /plot config)");
        }
        if (!joueur.getInventory().contains(Material.WATER_BUCKET)) {
            ObjetsJoueur.donner(joueur, new ItemStack(Material.WATER_BUCKET));
        }
    }

    // ===== Affichage =====

    /** Montre l'étape en cours : la barre et un message cliquable. */
    public static void afficher(Player joueur) {
        EtapeDebut etape = etape(joueur);
        if (etape == null) return;
        dessinerBarre(joueur, etape);

        Component message = Component.text("➜ Étape " + (etape.ordinal() + 1) + "/" + EtapeDebut.values().length + " : ", NamedTextColor.GREEN)
                .append(Component.text(etape.getTitre(), NamedTextColor.YELLOW))
                .append(Component.text(" (+" + etape.getRecompense() + " $FB)", NamedTextColor.GOLD))
                .append(Component.newline())
                .append(Component.text("   " + etape.getAide(), NamedTextColor.GRAY));
        if (etape.getCommande() != null) {
            message = message.append(Component.text(" Clique ici ou tape " + etape.getCommande(), NamedTextColor.WHITE))
                    .clickEvent(ClickEvent.runCommand(etape.getCommande()));
        }
        joueur.sendMessage(message);
    }

    private static void dessinerBarre(Player joueur, EtapeDebut etape) {
        BossBar barre = barres.computeIfAbsent(joueur.getUniqueId(), k -> Bukkit.createBossBar("", BarColor.GREEN, BarStyle.SOLID));
        String suite = etape.getCommande() != null ? " §7— §f" + etape.getCommande()
                : " §7— §f" + Aventure.donnees(joueur.getUniqueId()).debutJetons + "/" + EtapeDebut.JETONS_A_GAGNER;
        barre.setTitle("§aÉtape " + (etape.ordinal() + 1) + "/" + EtapeDebut.values().length + " §7: §e" + etape.getTitre() + suite);
        barre.setProgress((double) etape.ordinal() / EtapeDebut.values().length);
        barre.addPlayer(joueur); // sans effet s'il la voit déjà
    }

    private static void retirerBarre(UUID joueur) {
        BossBar barre = barres.remove(joueur);
        if (barre != null) barre.removeAll();
    }

    // ===== Connexion =====

    @EventHandler
    public void onConnexion(PlayerJoinEvent event) {
        Player joueur = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(Aventure.getPlugin(), () -> {
            if (!joueur.isOnline() || !enCours(joueur)) return;
            if (etape(joueur) == EtapeDebut.PLOT) {
                joueur.sendMessage("§6§l✦ Bienvenue sur FarmLand ! §e5 petites étapes pour bien démarrer, avec une récompense à chacune. §8(/guide passer pour les ignorer)");
            }
            afficher(joueur);
        }, DELAI_ARRIVEE);
    }

    @EventHandler
    public void onDeconnexion(PlayerQuitEvent event) {
        retirerBarre(event.getPlayer().getUniqueId());
    }
}
