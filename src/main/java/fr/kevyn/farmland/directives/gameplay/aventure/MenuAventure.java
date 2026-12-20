package fr.kevyn.farmland.directives.gameplay.aventure;

import fr.kevyn.farmland.directives.gameplay.objet.CustomItemType;
import fr.kevyn.farmland.directives.infrastructure.Glyphes;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Une page de l'Aventure (carnet, compagnons, commandes, cadeau). L'accueil est celui de /guide.
 * Le menu est retrouvé par son InventoryHolder : rien ne reste en mémoire une fois fermé.
 */
public final class MenuAventure implements InventoryHolder {

    static final String RETOUR_GUIDE = "guide";

    private final PageAventure page;
    private final Map<Integer, String> actions = new HashMap<>();
    private final Inventory inventaire;

    private MenuAventure(PageAventure page) {
        this.page = page;
        this.inventaire = Bukkit.createInventory(this, page.lignes() * 9,
                Glyphes.titreAvecFond(page.fond(), "Guide ▸ " + page.titre()));
    }

    @Override
    public @NotNull Inventory getInventory() { return inventaire; }

    PageAventure getPage() { return page; }

    String actionDuSlot(int slot) { return actions.get(slot); }

    public static void ouvrir(Player joueur, PageAventure page) {
        MenuAventure menu = new MenuAventure(page);
        page.remplir(menu, joueur);
        joueur.openInventory(menu.inventaire);
    }

    public void retour(int slot) {
        bouton(slot, CustomItemType.ARROW_PREV.create(), "§7← Retour au guide", List.of(), RETOUR_GUIDE);
    }

    public void bouton(int slot, ItemStack item, String nom, List<String> lore, String action) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(nom);
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        inventaire.setItem(slot, item);
        if (action != null) actions.put(slot, action);
    }

    /** Objet avec un modèle du resource pack (custom:<modele>). */
    public static ItemStack objet(String modele, Material base, boolean brillant) {
        ItemStack item = new ItemStack(base);
        ItemMeta meta = item.getItemMeta();
        meta.setItemModel(new NamespacedKey("custom", modele));
        if (brillant) meta.setEnchantmentGlintOverride(true);
        item.setItemMeta(meta);
        return item;
    }

    /** Barre de progression en 10 cases, comme dans le guide. */
    public static String barre(long valeur, long maximum) {
        int pleins = maximum <= 0 ? 0 : (int) Math.max(0, Math.min(10, valeur * 10 / maximum));
        return "§a" + "■".repeat(pleins) + "§8" + "■".repeat(10 - pleins);
    }
}
