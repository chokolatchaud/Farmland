package fr.kevyn.farmland.directives.gameplay.aventure;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** Une page de l'Aventure. L'identifiant sert aussi dans l'action « aventure:<id> » du guide. */
public interface PageAventure {

    String id();

    String titre();

    /** Fond illustré du resource pack (voir Glyphes). */
    String fond();

    int lignes();

    /** Icône et résumé affichés sur l'accueil du guide. */
    ItemStack icone();

    String nom();

    List<String> resume(Player joueur);

    void remplir(MenuAventure menu, Player joueur);

    /** Clic sur un bouton de la page ; vrai s'il faut réafficher la page. */
    boolean clic(Player joueur, String action);
}
