package fr.kevyn.farmland.directives.gameplay.aventure.compagnons;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.MenuAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Carnet;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Le compagnon suit son joueur : un simple affichage 3D (ItemDisplay), sans IA,
 * sans collision et jamais enregistré dans le monde.
 * Le joueur bouge : il suit derrière l'épaule ; le joueur s'arrête : il vient se montrer devant.
 */
public final class Compagnons implements Listener {

    private static final long PERIODE = 2L; // ticks
    private static final float TAILLE = 0.45f;
    private static final double DISTANCE_MAX = 10;
    private static final int PAUSE = 40; // passages sans bouger avant de venir devant (4 s)

    private static final class Suivi {
        ItemDisplay affichage;
        Compagnon type;
        Location joueurAvant;
        int immobile;
        int age;
    }

    private static final Map<UUID, Suivi> suivis = new HashMap<>();

    public static void activer() {
        Carnet.setBonus(Compagnons::bonus);
        Bukkit.getScheduler().runTaskTimer(Aventure.getPlugin(), Compagnons::bouger, 20L, PERIODE);
    }

    // ===== Possession =====

    public static boolean possede(UUID joueur, Compagnon c) {
        if (c == Compagnon.DRAGONNET) return Carnet.carnetComplet(joueur);
        if (c.getMetier() != null) return Carnet.pageComplete(joueur, c.getMetier());
        return Aventure.donnees(joueur).compagnonsAchetes.contains(c.name());
    }

    public static Compagnon actif(UUID joueur) {
        Compagnon c = Compagnon.depuisNom(Aventure.donnees(joueur).compagnonActif);
        return c != null && possede(joueur, c) ? c : null;
    }

    static double bonus(UUID joueur, JobType metier) {
        Compagnon c = actif(joueur);
        return c == null ? 0 : c.bonus(metier);
    }

    /** Achète le compagnon (déjà confirmé par le joueur) et l'appelle tout de suite. */
    static void acheter(Player joueur, Compagnon c) {
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (ps == null || c.getPrix() <= 0 || possede(joueur.getUniqueId(), c)) return;
        if (ps.getMoney() < c.getPrix()) {
            joueur.sendMessage(MessageColor.RED.apply("Solde insuffisant : il te faut " + c.getPrix() + " $FB (tu as " + ps.getMoney() + " $FB)."));
            return;
        }
        ps.setMoney(ps.getMoney() - c.getPrix());
        Aventure.donnees(joueur.getUniqueId()).compagnonsAchetes.add(c.name());
        JournalEvenements.enregistrer("achat_compagnon", joueur.getName(), c.name() + " -" + c.getPrix() + " $FB, solde " + ps.getMoney() + " $FB");
        joueur.playSound(joueur.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.4f);
        appeler(joueur, c);
    }

    static void appeler(Player joueur, Compagnon c) {
        if (!possede(joueur.getUniqueId(), c)) return;
        Aventure.donnees(joueur.getUniqueId()).compagnonActif = c.name();
        Aventure.sauvegarderPlusTard();
        joueur.sendMessage(MessageColor.GREEN.apply("✔ " + c.getNom() + " te suit maintenant !"));
    }

    static void renvoyer(Player joueur) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        if (d.compagnonActif == null) return;
        d.compagnonActif = null;
        Aventure.sauvegarderPlusTard();
        retirer(joueur.getUniqueId());
        joueur.sendMessage(MessageColor.GRAY.apply("Ton compagnon se repose."));
    }

    // ===== Déplacement =====

    private static void bouger() {
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            UUID id = joueur.getUniqueId();
            Compagnon c = joueur.getGameMode() == GameMode.SPECTATOR || joueur.isDead() || joueur.isInvisible() ? null : actif(id);
            if (c == null) {
                retirer(id);
                continue;
            }
            suivre(joueur, c);
        }
    }

    private static void suivre(Player joueur, Compagnon c) {
        Suivi s = suivis.computeIfAbsent(joueur.getUniqueId(), k -> new Suivi());
        Location l = joueur.getLocation();
        boolean bouge = s.joueurAvant == null || s.joueurAvant.getWorld() != l.getWorld() || s.joueurAvant.distanceSquared(l) > 0.0025;
        s.immobile = bouge ? 0 : Math.min(PAUSE, s.immobile + 1);
        s.joueurAvant = l.clone();
        s.age++;

        boolean devant = s.immobile >= PAUSE;
        Vector avant = new Vector(-Math.sin(Math.toRadians(l.getYaw())), 0, Math.cos(Math.toRadians(l.getYaw())));
        Vector droite = new Vector(-avant.getZ(), 0, avant.getX());
        Location cible = l.clone()
                .add(avant.multiply(devant ? 1.8 : -0.6))
                .add(droite.multiply(1.1))
                .add(0, 1.15 + Math.sin(s.age * 0.15) * 0.12, 0);

        ItemDisplay a = s.affichage;
        if (a == null || !a.isValid() || s.type != c || a.getWorld() != l.getWorld() || a.getLocation().distance(cible) > DISTANCE_MAX) {
            if (a != null) a.remove();
            cible.setPitch(0);
            s.type = c;
            s.affichage = l.getWorld().spawn(cible, ItemDisplay.class, d -> {
                d.setPersistent(false);
                d.setItemStack(MenuAventure.objet(c.getModele(), Material.PAPER, false));
                d.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(TAILLE), new Quaternionf()));
                d.setTeleportDuration(3);
                d.setViewRange(0.5f);
            });
            return;
        }
        Location ou = a.getLocation();
        Vector pas = cible.toVector().subtract(ou.toVector()).multiply(0.3);
        // devant : il regarde son joueur ; sinon il regarde la même direction que lui
        float angle = l.getYaw();
        if (devant) {
            Vector vers = l.toVector().subtract(ou.toVector());
            angle = (float) Math.toDegrees(Math.atan2(-vers.getX(), vers.getZ()));
        }
        ou.add(pas);
        ou.setYaw(angle);
        ou.setPitch(0);
        a.teleport(ou);
    }

    private static void retirer(UUID joueur) {
        Suivi s = suivis.remove(joueur);
        if (s != null && s.affichage != null) s.affichage.remove();
    }

    /** À l'arrêt du serveur : aucun affichage ne reste dans les mondes. */
    public static void retirerTous() {
        for (Suivi s : suivis.values()) if (s.affichage != null) s.affichage.remove();
        suivis.clear();
    }

    @EventHandler
    public void onDepart(PlayerQuitEvent event) {
        retirer(event.getPlayer().getUniqueId());
    }
}
