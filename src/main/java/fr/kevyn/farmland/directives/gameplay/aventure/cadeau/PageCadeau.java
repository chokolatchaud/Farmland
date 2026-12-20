package fr.kevyn.farmland.directives.gameplay.aventure.cadeau;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.MenuAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.PageAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Carnet;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Rarete;
import fr.kevyn.farmland.directives.gameplay.aventure.debut.DebutGuide;
import fr.kevyn.farmland.directives.gameplay.missions.MissionsCalc;
import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** /cadeau : un cadeau par jour, de plus en plus gros pendant 7 jours de suite. */
public final class PageCadeau implements PageAventure, Listener {

    private static final int PREMIER_SLOT = 19;
    private static final long DELAI_RAPPEL = 20L * 6; // juste après le rappel des missions

    @Override public String id() { return "cadeau"; }

    @Override public String titre() { return "Cadeau du jour"; }

    @Override public String fond() { return Glyphes.FOND_CADEAU; }

    @Override public int lignes() { return 4; }

    @Override public ItemStack icone() { return CustomItemType.AVENTURE_CADEAU.create(); }

    @Override public String nom() { return "§c§lCadeau du jour"; }

    private static boolean disponible(Player joueur) {
        return CadeauCalc.disponible(Aventure.donnees(joueur.getUniqueId()).dernierCadeau, LocalDate.now());
    }

    @Override
    public List<String> resume(Player joueur) {
        return List.of("§7Reviens chaque jour : il grossit.",
                disponible(joueur) ? "§a➜ Ton cadeau t'attend !" : "§7Prochain cadeau dans §f" + tempsRestant());
    }

    private static String tempsRestant() {
        return MissionsCalc.tempsAvantMinuit(LocalTime.now().toSecondOfDay());
    }

    @Override
    public void remplir(MenuAventure menu, Player joueur) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        boolean dispo = disponible(joueur);
        int jourDispo = dispo ? CadeauCalc.jourSuivant(d.dernierCadeau, d.serieCadeau, LocalDate.now()) : 0;
        int dejaPris = dispo ? jourDispo - 1 : d.serieCadeau;
        menu.bouton(4, icone(), nom(), List.of(
                "§7Un cadeau par jour, 7 jours de suite.",
                "§7Un jour manqué : la série repart du début.",
                "",
                dispo ? "§a➜ Clique sur le jour " + jourDispo + " !" : "§7Prochain cadeau dans §f" + tempsRestant()), null);
        for (int jour = 1; jour <= CadeauCalc.MONTANTS.length; jour++) {
            List<String> lore = new ArrayList<>();
            lore.add("§7Contenu : §6" + CadeauCalc.MONTANTS[jour - 1] + " $FB");
            if (CadeauCalc.avecTrouvaille(jour) && Carnet.estActif()) lore.add(jour == 7 ? "§7+ une trouvaille §9rare §7ou mieux" : "§7+ une trouvaille");
            lore.add("");
            boolean pris = jour <= dejaPris;
            lore.add(pris ? "§a✔ Reçu" : jour == jourDispo ? "§eClic : ouvrir" : "§8Pas encore");
            menu.bouton(PREMIER_SLOT + jour - 1, MenuAventure.objet(pris ? "cadeau_ouvert" : "aventure_cadeau", Material.PAPER, jour == jourDispo),
                    (jour == jourDispo ? "§a§l" : pris ? "§7§l" : "§c§l") + "Jour " + jour, lore, jour == jourDispo ? "ouvrir" : null);
        }
        menu.retour(27);
    }

    @Override
    public boolean clic(Player joueur, String action) {
        if (!action.equals("ouvrir") || !disponible(joueur)) return true;
        if (PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId()) == null) return false;
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        LocalDate aujourdhui = LocalDate.now();
        int jour = CadeauCalc.jourSuivant(d.dernierCadeau, d.serieCadeau, aujourdhui);
        d.serieCadeau = jour;
        d.dernierCadeau = aujourdhui.toString();
        int verse = Aventure.verser(joueur, CadeauCalc.MONTANTS[jour - 1], "cadeau", "jour " + jour);
        Aventure.sauvegarderPlusTard();
        joueur.sendMessage("§c✦ Cadeau du jour " + jour + "/7 : §a+" + Glyphes.argent(verse, "§6"));
        joueur.playSound(joueur.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.3f);
        if (CadeauCalc.avecTrouvaille(jour)) {
            JobType[] metiers = JobType.values();
            Carnet.offrir(joueur, metiers[ThreadLocalRandom.current().nextInt(metiers.length)], jour == 7 ? Rarete.RARE : Rarete.COMMUNE);
        }
        return true;
    }

    @EventHandler
    public void onConnexion(PlayerJoinEvent event) {
        Player joueur = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(Aventure.getPlugin(), () -> {
            if (!joueur.isOnline() || !disponible(joueur) || DebutGuide.enCours(joueur)) return;
            joueur.sendMessage(Component.text("✦ Ton cadeau du jour t'attend", NamedTextColor.RED)
                    .append(Component.text(" — clique ici pour l'ouvrir", NamedTextColor.GRAY))
                    .clickEvent(ClickEvent.runCommand("/cadeau")));
        }, DELAI_RAPPEL);
    }
}
