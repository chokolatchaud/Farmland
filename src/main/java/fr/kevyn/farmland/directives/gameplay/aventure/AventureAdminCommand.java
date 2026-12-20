package fr.kevyn.farmland.directives.gameplay.aventure;

import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Carnet;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Trouvaille;
import fr.kevyn.farmland.directives.gameplay.aventure.debut.DebutGuide;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * /aventureadmin trouvaille <joueur> <nom|metier|tout> : donner des trouvailles (avec leurs primes).
 * /aventureadmin debut <joueur> : relancer le début de partie guidé, récompenses comprises.
 * /aventureadmin reset <joueur> : effacer ses données Aventure (pas son argent).
 */
public final class AventureAdminCommand implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("farmland.admin")) {
            sender.sendMessage(MessageColor.RED.apply("Vous n'avez pas la permission d'utiliser cette commande."));
            return true;
        }
        if (args.length < 2) return usage(sender);
        Player cible = Bukkit.getPlayerExact(args[1]);
        if (cible == null) {
            sender.sendMessage(MessageColor.RED.apply("Joueur introuvable ou hors ligne : " + args[1]));
            return true;
        }
        if (args[0].equalsIgnoreCase("reset")) {
            Aventure.effacer(cible.getUniqueId());
            sender.sendMessage(MessageColor.GREEN.apply("Données Aventure de " + cible.getName() + " effacées."));
            return true;
        }
        if (args[0].equalsIgnoreCase("debut")) {
            sender.sendMessage(DebutGuide.recommencer(cible)
                    ? MessageColor.GREEN.apply("Début de partie relancé pour " + cible.getName() + ".")
                    : MessageColor.RED.apply("Le début de partie est désactivé."));
            return true;
        }
        if (!args[0].equalsIgnoreCase("trouvaille") || args.length < 3) return usage(sender);
        if (!Carnet.estActif()) {
            sender.sendMessage(MessageColor.RED.apply("Le carnet est désactivé."));
            return true;
        }
        String quoi = args[2].toUpperCase(Locale.ROOT);
        int n = 0;
        for (Trouvaille t : Trouvaille.values()) {
            if (!quoi.equals("TOUT") && !quoi.equals(t.name()) && !quoi.equals(t.getMetier().name())) continue;
            Carnet.donner(cible, t);
            n++;
        }
        sender.sendMessage(n == 0 ? MessageColor.RED.apply("Trouvaille ou métier inconnu : " + args[2])
                : MessageColor.GREEN.apply(n + " trouvaille(s) données à " + cible.getName() + "."));
        return true;
    }

    private static boolean usage(CommandSender sender) {
        sender.sendMessage(MessageColor.YELLOW.apply("Usage : /aventureadmin trouvaille <joueur> <nom|metier|tout>, /aventureadmin debut <joueur>, ou /aventureadmin reset <joueur>"));
        return true;
    }
}
