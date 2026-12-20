package fr.kevyn.farmland.directives.gameplay.aventure;

import fr.kevyn.farmland.directives.gameplay.guide.GuideMenu;
import fr.kevyn.farmland.directives.gameplay.guide.GuideMenuListener;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** /carnet, /compagnon, /commandes, /cadeau : ouvrent leur page. /aventure ouvre le guide, seul menu d'accueil. */
public final class AventureCommand implements CommandExecutor {

    private final String page; // null = accueil du guide

    public AventureCommand(String page) {
        this.page = page;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player joueur)) {
            sender.sendMessage(MessageColor.RED.apply("Seul un joueur peut ouvrir ce menu."));
            return true;
        }
        if (PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId()) == null) {
            joueur.sendMessage(MessageColor.RED.apply("Tes données ne sont pas encore chargées, réessaie."));
            return true;
        }
        if (page == null) {
            GuideMenuListener.ouvrir(Aventure.getPlugin(), joueur, GuideMenu.Page.ACCUEIL, false);
            return true;
        }
        if (Aventure.page(page) == null) {
            joueur.sendMessage(MessageColor.RED.apply("Cette activité est désactivée pour le moment."));
            return true;
        }
        MenuAventure.ouvrir(joueur, Aventure.page(page));
        return true;
    }
}
