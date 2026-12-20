package fr.kevyn.farmland.directives.gameplay.aventure;

import fr.kevyn.farmland.directives.gameplay.guide.GuideMenu;
import fr.kevyn.farmland.directives.gameplay.guide.GuideMenuListener;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

/** Clics dans les pages de l'Aventure : rien ne peut y être pris ni posé. */
public final class AventureListener implements Listener {

    @EventHandler
    public void onGlisser(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof MenuAventure) event.setCancelled(true);
    }

    @EventHandler
    public void onClic(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof MenuAventure menu)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player joueur)) return;

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= event.getView().getTopInventory().getSize()) return; // clic dans son inventaire
        String action = menu.actionDuSlot(slot);
        if (action == null) return;
        joueur.playSound(joueur.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);

        // On n'ouvre pas un menu pendant le clic dans un autre : tick suivant.
        Bukkit.getScheduler().runTask(Aventure.getPlugin(), () -> {
            if (!joueur.isOnline()) return;
            if (action.equals(MenuAventure.RETOUR_GUIDE)) {
                GuideMenuListener.ouvrir(Aventure.getPlugin(), joueur, GuideMenu.Page.ACCUEIL, false);
            } else if (menu.getPage().clic(joueur, action)) {
                MenuAventure.ouvrir(joueur, menu.getPage());
            }
        });
    }
}
