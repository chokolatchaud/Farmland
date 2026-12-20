package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.MenuAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.PageAventure;
import fr.kevyn.farmland.directives.gameplay.menus.MenuBag;
import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** /carnet : une ligne par métier, une case par trouvaille. */
public final class PageCarnet implements PageAventure {

    @Override public String id() { return "carnet"; }

    @Override public String titre() { return "Carnet"; }

    @Override public String fond() { return Glyphes.FOND_CARNET; }

    @Override public int lignes() { return 6; }

    @Override public ItemStack icone() { return CustomItemType.AVENTURE_CARNET.create(); }

    @Override public String nom() { return "§6§lCarnet de trouvailles"; }

    @Override
    public List<String> resume(Player joueur) {
        int n = CarnetCalc.decouvertes(Aventure.donnees(joueur.getUniqueId()).trouvailles);
        return List.of("§7Objets rares trouvés en travaillant.",
                MenuAventure.barre(n, Trouvaille.values().length) + " §f" + n + "/" + Trouvaille.values().length);
    }

    @Override
    public void remplir(MenuAventure menu, Player joueur) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        int total = CarnetCalc.decouvertes(d.trouvailles);
        menu.retour(0);
        menu.bouton(4, icone(), nom(), List.of(
                "§7Travaille un métier avec son outil :",
                "§7tu déniches parfois un objet rare.",
                "",
                "§7Déjà trouvé ? Il te rapporte une prime.",
                "§7Page complète : §6+" + CarnetCalc.PRIME_PAGE + " $FB §7et son compagnon",
                "",
                MenuAventure.barre(total, Trouvaille.values().length) + " §f" + total + "/" + Trouvaille.values().length), null);

        int ligne = 1;
        for (JobType job : JobType.values()) {
            List<Trouvaille> liste = Trouvaille.de(job);
            int n = CarnetCalc.decouvertes(d.trouvailles, job);
            menu.bouton(ligne * 9 + 1, MenuBag.jetonItem(Aventure.metierMarche(job)), "§6§l" + Aventure.nom(job), List.of(
                    MenuAventure.barre(n, liste.size()) + " §f" + n + "/" + liste.size(),
                    n == liste.size() ? "§a✔ Page complète" : "§7Page complète : §6+" + CarnetCalc.PRIME_PAGE + " $FB"), null);
            for (int i = 0; i < liste.size(); i++) {
                Trouvaille t = liste.get(i);
                Rarete r = t.getRarete();
                int nombre = d.trouvailles.getOrDefault(t.name(), 0);
                int slot = ligne * 9 + 3 + i;
                if (nombre > 0) {
                    menu.bouton(slot, MenuAventure.objet(t.getModele(), Material.PAPER, r == Rarete.LEGENDAIRE),
                            r.getCouleur() + "§l" + t.getNom(), List.of(
                                    r.getCouleur() + r.getNom(),
                                    "§7§o" + t.getTexte(),
                                    "",
                                    "§7Trouvée §f" + nombre + " §7fois",
                                    "§7Prime si tu la retrouves : §6" + r.getPrime() + " $FB"), null);
                } else {
                    menu.bouton(slot, MenuAventure.objet("trouvaille_inconnue", Material.GRAY_DYE, false), "§8§l? ? ?", List.of(
                            r.getCouleur() + r.getNom(),
                            "§7Se trouve avec le métier §f" + Aventure.nom(job)), null);
                }
            }
            ligne++;
        }
    }

    @Override public boolean clic(Player joueur, String action) { return false; }
}
