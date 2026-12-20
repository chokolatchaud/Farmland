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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menu /aventure : l'accueil (une case par nouveauté) ou une page.
 * Le menu est retrouvé par son InventoryHolder : rien ne reste en mémoire une fois fermé.
 */
public final class MenuAventure implements InventoryHolder {

    private static final int[] SLOTS_ACCUEIL = {19, 21, 23, 25};

    private final PageAventure page; // null = accueil
    private final Map<Integer, String> actions = new HashMap<>();
    private final Inventory inventaire;

    private MenuAventure(PageAventure page) {
        this.page = page;
        this.inventaire = Bukkit.createInventory(this, page == null ? 36 : page.lignes() * 9, page == null
                ? Glyphes.titreAvecFond(Glyphes.FOND_BOUTIQUE, "✦ Aventure")
                : Glyphes.titreAvecFond(page.fond(), "Aventure ▸ " + page.titre()));
    }

    @Override
    public @NotNull Inventory getInventory() { return inventaire; }

    PageAventure getPage() { return page; }

    String actionDuSlot(int slot) { return actions.get(slot); }

    /** Ouvre une page, ou l'accueil si page vaut null. */
    public static void ouvrir(Player joueur, PageAventure page) {
        MenuAventure menu = new MenuAventure(page);
        if (page == null) menu.accueil(joueur);
        else page.remplir(menu, joueur);
        joueur.openInventory(menu.inventaire);
    }

    private void accueil(Player joueur) {
        bouton(4, CustomItemType.AVENTURE.create(), "§6§lAventure", List.of(
                "§7Tes trouvailles, tes compagnons",
                "§7et ce qu'il y a à faire aujourd'hui."), null);
        int i = 0;
        for (PageAventure p : Aventure.pages()) {
            if (i >= SLOTS_ACCUEIL.length) break;
            List<String> lore = new ArrayList<>(p.resume(joueur));
            lore.add("");
            lore.add("§eClic pour ouvrir");
            bouton(SLOTS_ACCUEIL[i++], p.icone(), p.nom(), lore, "page:" + p.id());
        }
        bouton(31, CustomItemType.ARROW_PREV.create(), "§7← Retour au guide", List.of(), "cmd:guide");
    }

    public void retour(int slot) {
        bouton(slot, CustomItemType.ARROW_PREV.create(), "§7← Retour à l'aventure", List.of(), "page:accueil");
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
