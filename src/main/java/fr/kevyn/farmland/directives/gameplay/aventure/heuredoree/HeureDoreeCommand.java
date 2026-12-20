package fr.kevyn.farmland.directives.gameplay.aventure.heuredoree;

import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/** /heuredoree : voir l'heure dorée ; start <metier> et stop pour les admins. */
public final class HeureDoreeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!HeureDoree.estActif()) {
            sender.sendMessage(MessageColor.RED.apply("Cette activité est désactivée pour le moment."));
            return true;
        }
        if (args.length == 0 || !sender.hasPermission("farmland.admin")) {
            sender.sendMessage(HeureDoree.etat());
            return true;
        }
        if (args[0].equalsIgnoreCase("stop")) {
            HeureDoree.terminer();
            return true;
        }
        if (args[0].equalsIgnoreCase("start") && args.length >= 2) {
            try {
                HeureDoree.commencer(JobType.valueOf(args[1].toUpperCase(Locale.ROOT)));
                return true;
            } catch (IllegalArgumentException e) {
                // métier inconnu : on montre l'usage
            }
        }
        sender.sendMessage(MessageColor.YELLOW.apply("Usage : /heuredoree start <mineur|farmeur|pecheur|agriculteur|tueur>, ou /heuredoree stop"));
        return true;
    }
}
