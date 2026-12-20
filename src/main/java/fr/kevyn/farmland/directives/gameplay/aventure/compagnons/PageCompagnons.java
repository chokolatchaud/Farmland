package fr.kevyn.farmland.directives.gameplay.aventure.compagnons;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.MenuAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.PageAventure;
import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** /compagnon : choisir, acheter ou renvoyer son compagnon. */
public final class PageCompagnons implements PageAventure {

    private static final int[] SLOTS = {11, 12, 14, 15, 20, 21, 23, 24};
    private static final long CONFIRMATION_MS = 10_000L;

    private record Demande(Compagnon compagnon, long heure) { }

    private final Map<UUID, Demande> demandes = new HashMap<>();

    @Override public String id() { return "compagnon"; }

    @Override public String titre() { return "Compagnons"; }

    @Override public String fond() { return Glyphes.FOND_COMPAGNONS; }

    @Override public int lignes() { return 4; }

    @Override public ItemStack icone() { return CustomItemType.AVENTURE_COMPAGNON.create(); }

    @Override public String nom() { return "§a§lCompagnons"; }

    @Override
    public List<String> resume(Player joueur) {
        Compagnon c = Compagnons.actif(joueur.getUniqueId());
        int n = 0;
        for (Compagnon k : Compagnon.values()) if (Compagnons.possede(joueur.getUniqueId(), k)) n++;
        return List.of("§7Un petit animal te suit partout.",
                "§7Avec toi : §f" + (c == null ? "personne" : c.getNom()),
                "§7Tu en as : §f" + n + "/" + Compagnon.values().length);
    }

    @Override
    public void remplir(MenuAventure menu, Player joueur) {
        UUID id = joueur.getUniqueId();
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(id);
        int argent = ps == null ? 0 : ps.getMoney();
        Compagnon actif = Compagnons.actif(id);
        menu.bouton(4, icone(), nom(), List.of(
                "§7Il te suit partout et t'aide",
                "§7à dénicher des trouvailles.",
                "",
                "§7Ton argent : " + Glyphes.argent(argent, "§6")), null);

        Compagnon[] tous = Compagnon.values();
        for (int i = 0; i < tous.length && i < SLOTS.length; i++) {
            Compagnon c = tous[i];
            boolean possede = Compagnons.possede(id, c);
            List<String> lore = new ArrayList<>();
            lore.add("§7Trouvailles : §a+" + Math.round(bonusAffiche(c) * 100) + " % "
                    + (c.getMetier() == null ? "§7(tous les métiers)" : "§7(" + Aventure.nom(c.getMetier()) + ")"));
            lore.add("");
            if (c == actif) lore.add("§a✔ Avec toi");
            else if (possede) lore.add("§eClic : l'appeler");
            else if (c == Compagnon.DRAGONNET) lore.add("§7Complète §ftout le carnet §7pour le débloquer.");
            else if (c.getMetier() != null) lore.add("§7Complète la page §f" + Aventure.nom(c.getMetier()) + " §7du carnet.");
            else {
                lore.add("§7Prix : §6" + c.getPrix() + " $FB");
                lore.add(argent >= c.getPrix() ? "§eClic : adopter §7(clique 2 fois pour confirmer)" : "§cPas assez d'argent");
            }
            String action = c == actif || (!possede && c.getPrix() == 0) ? null : c.name();
            menu.bouton(SLOTS[i], MenuAventure.objet(c.getModele(), Material.PAPER, c == actif),
                    (possede ? "§a§l" : "§7§l") + c.getNom(), lore, action);
        }
        if (actif != null) {
            menu.bouton(31, new ItemStack(Material.BARRIER), "§c§lLe laisser se reposer", List.of("§7Il ne te suivra plus."), "renvoyer");
        }
        menu.retour(27);
    }

    private static double bonusAffiche(Compagnon c) {
        return c.bonus(c.getMetier());
    }

    @Override
    public boolean clic(Player joueur, String action) {
        if (action.equals("renvoyer")) {
            Compagnons.renvoyer(joueur);
            return true;
        }
        Compagnon c = Compagnon.depuisNom(action);
        if (c == null) return false;
        if (Compagnons.possede(joueur.getUniqueId(), c)) {
            Compagnons.appeler(joueur, c);
            return true;
        }
        Demande d = demandes.remove(joueur.getUniqueId());
        if (d != null && d.compagnon() == c && System.currentTimeMillis() - d.heure() <= CONFIRMATION_MS) {
            Compagnons.acheter(joueur, c);
            return true;
        }
        demandes.put(joueur.getUniqueId(), new Demande(c, System.currentTimeMillis()));
        joueur.sendMessage(MessageColor.YELLOW.apply("Adopter " + c.getNom() + " pour " + c.getPrix() + " $FB ? Clique encore pour confirmer."));
        return false;
    }
}
