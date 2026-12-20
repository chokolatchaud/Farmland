package fr.kevyn.farmland.directives.gameplay.aventure.commandes;

import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.DonneesAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.MenuAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.PageAventure;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Carnet;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Rarete;
import fr.kevyn.farmland.directives.gameplay.menus.MenuBag;
import fr.kevyn.farmland.directives.gameplay.missions.MissionsCalc;
import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.directives.marché.calcul.MarketCalc;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import fr.kevyn.farmland.doonees.marche.MarketHolder;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** /commandes : livrer des jetons à un villageois contre un bon prix. */
public final class PageCommandes implements PageAventure {

    private static final int[] SLOTS = {20, 22, 24};

    @Override public String id() { return "commandes"; }

    @Override public String titre() { return "Commandes"; }

    @Override public String fond() { return Glyphes.FOND_COMMANDES; }

    @Override public int lignes() { return 4; }

    @Override public ItemStack icone() { return CustomItemType.AVENTURE_COMMANDES.create(); }

    @Override public String nom() { return "§e§lCommandes des villageois"; }

    /** Données du joueur, avec les livraisons remises à zéro si le jour a changé. */
    private static DonneesAventure duJour(Player joueur) {
        DonneesAventure d = Aventure.donnees(joueur.getUniqueId());
        String aujourdhui = LocalDate.now().toString();
        if (!aujourdhui.equals(d.jourCommandes)) {
            d.jourCommandes = aujourdhui;
            d.commandesLivrees = new HashSet<>();
        }
        return d;
    }

    @Override
    public List<String> resume(Player joueur) {
        return List.of("§7Livre des jetons, mieux payés qu'au marché.",
                "§7Livrées aujourd'hui : §f" + duJour(joueur).commandesLivrees.size() + "/" + CommandesCalc.NOMBRE);
    }

    @Override
    public void remplir(MenuAventure menu, Player joueur) {
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (ps == null) return;
        DonneesAventure d = duJour(joueur);
        menu.bouton(4, icone(), nom(), List.of(
                "§73 commandes par jour, payées au-dessus",
                "§7du prix normal, sans faire baisser le marché.",
                "",
                "§7Nouvelles commandes dans §f" + MissionsCalc.tempsAvantMinuit(LocalTime.now().toSecondOfDay())), null);

        List<CommandesCalc.Commande> liste = CommandesCalc.tirer(joueur.getUniqueId(), LocalDate.now());
        for (int i = 0; i < liste.size(); i++) {
            CommandesCalc.Commande c = liste.get(i);
            String metier = Aventure.metierMarche(c.metier());
            int stock = ps.getJobTokens(c.metier());
            boolean livree = d.commandesLivrees.contains(i);
            List<String> lore = new ArrayList<>();
            lore.add("§7§o" + c.phrase());
            lore.add("");
            lore.add("§7Demande : §b" + c.quantite() + " jetons " + Aventure.nom(c.metier()));
            lore.add("§7Paie : §6" + c.prix() + " $FB §a(+" + c.taille().bonus + " %)");
            if (c.taille() == CommandesCalc.Taille.GRANDE && Carnet.estActif()) lore.add("§7Et une trouvaille §9rare §7ou mieux !");
            if (livree) {
                lore.add("");
                lore.add("§a✔ Livrée");
            } else {
                lore.add("§8Au marché en ce moment : " + MarketCalc.estimer(metier, MarketHolder.get(), c.quantite()).gain() + " $FB");
                lore.add("");
                lore.add(MenuAventure.barre(stock, c.quantite()) + " §f" + Math.min(stock, c.quantite()) + "/" + c.quantite());
                lore.add(stock >= c.quantite() ? "§eClic : livrer" : "§cIl te manque " + (c.quantite() - stock) + " jetons");
            }
            menu.bouton(SLOTS[i], livree ? new ItemStack(Material.LIME_DYE) : MenuBag.jetonItem(metier),
                    c.taille().couleur + "§l" + c.villageois() + " §7— " + c.taille().nom.toLowerCase() + " commande", lore,
                    livree ? null : "livrer:" + i);
        }
        menu.retour(27);
    }

    @Override
    public boolean clic(Player joueur, String action) {
        if (!action.startsWith("livrer:")) return false;
        int i = Integer.parseInt(action.substring(7));
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (ps == null) return false;
        DonneesAventure d = duJour(joueur);
        // Relue au moment du clic : si minuit est passé, c'est la commande du nouveau jour.
        CommandesCalc.Commande c = CommandesCalc.tirer(joueur.getUniqueId(), LocalDate.now()).get(i);
        if (d.commandesLivrees.contains(i)) return true;
        int stock = ps.getJobTokens(c.metier());
        if (stock < c.quantite()) {
            joueur.sendMessage(MessageColor.RED.apply("Il te manque " + (c.quantite() - stock) + " jetons " + Aventure.nom(c.metier()) + "."));
            return true;
        }
        d.commandesLivrees.add(i);
        ps.setJobTokens(c.metier(), stock - c.quantite());
        int paye = Aventure.verser(joueur, c.prix(), "commande", c.quantite() + "x " + c.metier().name());
        Aventure.sauvegarderPlusTard();
        joueur.sendMessage("§a✔ " + c.villageois() + " te remercie : §b-" + c.quantite() + " jetons " + Aventure.nom(c.metier())
                + " §a+" + Glyphes.argent(paye, "§6"));
        joueur.playSound(joueur.getLocation(), Sound.ENTITY_VILLAGER_YES, 0.8f, 1.0f);
        if (c.taille() == CommandesCalc.Taille.GRANDE) Carnet.offrir(joueur, c.metier(), Rarete.RARE);
        return true;
    }
}
