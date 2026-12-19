package fr.kevyn.farmland.directives.plot.interfaces;

import java.util.Arrays;
import java.util.List;

import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.doonees.menus.GameMenu;
import fr.kevyn.farmland.doonees.menus.TypeMenu;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;

import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;

public class MenuPlotUpgrade {

    /** Les premiers agrandissements restent a prix fixe, pour ne pas decourager les nouveaux */
    private static final int RANGS_DEBUT = 7;
    private static final int PRIX_DEBUT = 50;

    /** Nombre d'upgrades affiches par palier (le systeme est infini au-dela) */
    private static final int UPGRADES_PER_PAGE = 21;

    /** Le systeme est infini : conserve pour compatibilite mais n'est plus une limite dure */
    public static int getMaxUpgrades() {
        return UPGRADES_PER_PAGE;
    }

    /**
     * Cout reel (cote serveur) de l'upgrade au rang absolu donne.
     * Rangs 0 a 6 : prix fixe. Ensuite, 0,50 $FB par bloc de terrain gagne, a l'infini :
     * passer de (50 + 5 x rang) a 5 blocs de plus ajoute 525 + 50 x rang blocs,
     * soit 437 $FB au rang 7, puis 25 $FB de plus a chaque rang.
     */
    public static int getCost(int rank) {
        if (rank < 0) return -1;
        if (rank < RANGS_DEBUT) return PRIX_DEBUT;
        int blocsGagnes = 525 + 50 * rank;
        return blocsGagnes / 2;
    }
	
	public static Inventory createmenuplotUpgrade(String name, int page, PlayerServer playerserver) {

        int rankPlayer = playerserver.getUpgrade();
        int currentPage = rankPlayer / UPGRADES_PER_PAGE;

        String titre = MessageColor.DARK_GREEN.apply(name) + MessageColor.DARK_GRAY.apply(" | Palier " + (currentPage + 1));
        Inventory inv = Bukkit.createInventory(null, 54, fr.kevyn.farmland.directives.infrastructure.Glyphes.titreAvecFond(fr.kevyn.farmland.directives.infrastructure.Glyphes.FOND_AGRANDIR, titre));
        GameMenu plotupgrade = new GameMenu(inv, TypeMenu.PLOTUPGRADE);

        // fond illustré : pas de vitres

        int rankPlayerInPage = rankPlayer % UPGRADES_PER_PAGE;

        List<Integer> slots = Arrays.asList(
                1,2,3,4,5,6,7,
                19,20,21,22,23,24,25,
                37,38,39,40,41,42,43
        );

        int posInPage = 0;
        for (int slot : slots) {
            int absoluteRank = currentPage * UPGRADES_PER_PAGE + posInPage;
            int cost = getCost(absoluteRank);

            if (rankPlayerInPage > posInPage) {
                GameMenu.set_oneitem_menu(CustomItemType.UPGRADE_BOUGHT.create(), "Déjà acheté", slot, inv);
            } else if (rankPlayerInPage == posInPage) {
                // Prochain upgrade : le seul achetable
                GameMenu.set_oneitem_menu(CustomItemType.UPGRADE_LOCKED.create(), "Coût : " + cost + " $FB (+5 bordure) — Palier " + (currentPage + 1), slot, inv);
            } else {
                GameMenu.set_oneitem_menu(CustomItemType.UPGRADE_LOCKED.create(), "Verrouillé — " + cost + " $FB", slot, inv);
            }
            posInPage++;
        }

        return inv;
    }
	
	

}
