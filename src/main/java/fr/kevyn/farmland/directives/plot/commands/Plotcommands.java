package fr.kevyn.farmland.directives.plot.commands;

import fr.kevyn.farmland.FarmlandMain;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.directives.infrastructure.DebugLog;
import fr.kevyn.farmland.directives.plot.interfaces.MenuPlotConfig;
import fr.kevyn.farmland.directives.plot.interfaces.MenuPlotUpgrade;
import fr.kevyn.farmland.directives.plot.interfaces.MenuPlotVisit;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import fr.kevyn.farmland.directives.plot.gestion.Plot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Commandes joueur liées aux plots.
 */
public final class Plotcommands implements CommandExecutor {

    private final FarmlandMain plugin;

    public Plotcommands(FarmlandMain plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("farmland.plotcommands")) {
            sender.sendMessage(MessageColor.RED.apply("Vous n'avez pas la permission."));
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Seul un joueur peut exécuter cette commande !");
            return true;
        }

        Player player = (Player) sender;
        PlayerServer playerServer = PlayerserverHashMap.getInstance()
                .getplayerHaspMaps(player.getUniqueId());
        if (playerServer == null) {
            player.sendMessage(MessageColor.RED.apply("Erreur : vos données joueur sont introuvables."));
            return true;
        }

        if (!command.getName().equalsIgnoreCase("plot")
                && !command.getName().equalsIgnoreCase("p")) {
            return false;
        }

        if (args.length == 0) {
            player.sendMessage(MessageColor.YELLOW.apply(
                    "Sous-commande manquante. Utilise: /plot <add/unadd/trust/untrust/buy/visit/home/config/setspawnpoint/like/miser>"));
            return true;
        }

        // /plot add <joueur>
        if (args[0].equalsIgnoreCase("add")) {
            if (args.length < 2) {
                player.sendMessage(MessageColor.RED.apply("Usage: /plot add <joueur>"));
                return true;
            }
            String worldName = player.getWorld().getName();

            if (requireOwnPlot(player, playerServer) && canManagePlotAccess(player, playerServer, worldName, "")) {
                PlayerServer targetServer = PlayerserverHashMap.getInstance().getplayerHaspMaps(args[1]);

                if (targetServer == null || targetServer.getPlotdata() == null) {
                    player.sendMessage(MessageColor.RED.apply(
                            "Le joueur n'existe pas ou n'a jamais rejoint le serveur"));
                    return true;
                }

                if (targetServer.getUuid().equals(player.getUniqueId())) {
                    player.sendMessage(MessageColor.RED.apply("Tu ne peux pas t'ajouter toi-même !"));
                    return true;
                }

                Player targetPlayer = Bukkit.getPlayer(targetServer.getUuid());

                if (isNotAddedToPlot(targetPlayer, targetServer, worldName)
                        && isNotTrustedOnPlot(targetPlayer, targetServer, worldName)) {
                    targetServer.getPlotdata().AddAllplotadd(worldName);
                    JournalEvenements.enregistrer("plot_membre", player.getName(), "add " + targetServer.getName());
                    if (targetPlayer != null && targetPlayer.isOnline()) {
                        targetPlayer.sendMessage(MessageColor.GREEN.apply(
                                "Tu viens d'être add sur le plot de " + player.getName()));
                    }
                    player.sendMessage(MessageColor.GREEN.apply("Le joueur a été ajouté avec succès !"));
                } else {
                    player.sendMessage(MessageColor.RED.apply("Ce joueur est déjà Add/Trust"));
                }
                return true;
            }

            player.sendMessage(MessageColor.RED.apply("Tu n'as pas le droit"));
            return true;
        }

        // /plot unadd <joueur>
        if (args[0].equalsIgnoreCase("unadd")) {
            if (args.length < 2) {
                player.sendMessage(MessageColor.RED.apply("Usage: /plot unadd <joueur>"));
                return true;
            }
            String worldName = player.getWorld().getName();

            if (requireOwnPlot(player, playerServer) && canManagePlotAccess(player, playerServer, worldName, "")) {
                PlayerServer targetServer = PlayerserverHashMap.getInstance().getplayerHaspMaps(args[1]);
                if (targetServer == null || targetServer.getPlotdata() == null) {
                    player.sendMessage(MessageColor.RED.apply(
                            "Le joueur n'existe pas ou n'a jamais rejoint le serveur"));
                    return true;
                }

                Player targetPlayer = Bukkit.getPlayer(targetServer.getUuid());
                if (!isNotAddedToPlot(targetPlayer, targetServer, worldName)) {
                    targetServer.getPlotdata().RemoveAllplotadd(worldName);
                    JournalEvenements.enregistrer("plot_membre", player.getName(), "unadd " + targetServer.getName());
                    if (targetPlayer != null && targetPlayer.isOnline()) {
                        targetPlayer.sendMessage(MessageColor.RED.apply(
                                "Tu viens d'être unadd du plot de " + player.getName()));
                    }
                    player.sendMessage(MessageColor.GREEN.apply("Le joueur a été unadd avec succès !"));
                } else {
                    player.sendMessage(MessageColor.RED.apply("Ce joueur n'est pas Add"));
                }
                return true;
            }

            player.sendMessage(MessageColor.RED.apply("Tu n'as pas le droit"));
            return true;
        }

        // /plot trust <joueur>
        if (args[0].equalsIgnoreCase("trust")) {
            if (args.length < 2) {
                player.sendMessage(MessageColor.RED.apply("Usage: /plot trust <joueur>"));
                return true;
            }
            String worldName = player.getWorld().getName();

            if (requireOwnPlot(player, playerServer) && canManagePlotAccess(player, playerServer, worldName, "trust")) {
                PlayerServer targetServer = PlayerserverHashMap.getInstance().getplayerHaspMaps(args[1]);
                if (targetServer == null || targetServer.getPlotdata() == null) {
                    player.sendMessage(MessageColor.RED.apply(
                            "Le joueur n'existe pas ou n'a jamais rejoint le serveur"));
                    return true;
                }

                if (targetServer.getUuid().equals(player.getUniqueId())) {
                    player.sendMessage(MessageColor.RED.apply("Tu ne peux pas te trust toi-même !"));
                    return true;
                }

                Player targetPlayer = Bukkit.getPlayer(targetServer.getUuid());
                if (isNotTrustedOnPlot(targetPlayer, targetServer, worldName)) {
                    if (!isNotAddedToPlot(targetPlayer, targetServer, worldName)) {
                        targetServer.getPlotdata().RemoveAllplotadd(worldName);
                        player.sendMessage(MessageColor.YELLOW.apply(
                                "Le joueur a été automatiquement retiré de la liste ADD."));
                    }

                    targetServer.getPlotdata().AddAllplottrust(worldName);
                    JournalEvenements.enregistrer("plot_membre", player.getName(), "trust " + targetServer.getName());
                    if (targetPlayer != null && targetPlayer.isOnline()) {
                        targetPlayer.sendMessage(MessageColor.GREEN.apply(
                                "Tu viens d'être trust sur le plot de " + player.getName()));
                    }
                    player.sendMessage(MessageColor.GREEN.apply("Le joueur a été trust avec succès !"));
                } else {
                    player.sendMessage(MessageColor.RED.apply("Ce joueur est déjà Trust"));
                }
                return true;
            }

            player.sendMessage(MessageColor.RED.apply("Tu n'as pas le droit"));
            return true;
        }

        // /plot untrust <joueur>
        if (args[0].equalsIgnoreCase("untrust")) {
            if (args.length < 2) {
                player.sendMessage(MessageColor.RED.apply("Usage: /plot untrust <joueur>"));
                return true;
            }
            String worldName = player.getWorld().getName();

            if (requireOwnPlot(player, playerServer) && canManagePlotAccess(player, playerServer, worldName, "trust")) {
                PlayerServer targetServer = PlayerserverHashMap.getInstance().getplayerHaspMaps(args[1]);
                if (targetServer == null || targetServer.getPlotdata() == null) {
                    player.sendMessage(MessageColor.RED.apply(
                            "Le joueur n'existe pas ou n'a jamais rejoint le serveur"));
                    return true;
                }

                Player targetPlayer = Bukkit.getPlayer(targetServer.getUuid());
                if (!isNotTrustedOnPlot(targetPlayer, targetServer, worldName)) {
                    targetServer.getPlotdata().RemoveAllplottrust(worldName);
                    JournalEvenements.enregistrer("plot_membre", player.getName(), "untrust " + targetServer.getName());
                    if (targetPlayer != null && targetPlayer.isOnline()) {
                        targetPlayer.sendMessage(MessageColor.RED.apply(
                                "Tu viens d'être untrust du plot de " + player.getName()));
                    }
                    player.sendMessage(MessageColor.GREEN.apply("Le joueur a été untrust avec succès !"));
                } else {
                    player.sendMessage(MessageColor.GREEN.apply("Ce joueur n'est pas trust"));
                }
                return true;
            }

            player.sendMessage(MessageColor.RED.apply("Tu n'as pas le droit"));
            return true;
        }

        // /plot home
        if (args[0].equalsIgnoreCase("home") || args[0].equalsIgnoreCase("h")) {
            if (!requireOwnPlot(player, playerServer)) {
                return true;
            }

            String plotName = getOwnPlotName(playerServer);
            if (plotName == null || plotName.isBlank()) {
                player.sendMessage(MessageColor.RED.apply("Erreur : nom du plot introuvable."));
                return true;
            }

            World plotWorld = Plot.getWorldforname(plotName);
            if (plotWorld == null) {
                player.sendMessage(MessageColor.RED.apply("Erreur : monde introuvable"));
                return true;
            }

            // Point de spawn jamais réglé (nouveau joueur) : on cherche le sol, comme /plot visit
            // (avant : chute de 60 blocs, mortelle en survie).
            var plotData = playerServer.getPlotdata();
            if (plotData.getLocationspawnX() == 0 && plotData.getLocationspawnY() == 0 && plotData.getLocationspawnZ() == 0) {
                teleportSafe(plugin, player, playerServer, plotWorld);
                return true;
            }

            // Centre du bloc, comme /plot visit (avant : coin du bloc). La hauteur reste
            // celle du point de spawn choisi par le joueur (ex. dans une maison).
            Location location = new Location(plotWorld,
                    playerServer.getPlotdata().getLocationspawnX() + 0.5,
                    playerServer.getPlotdata().getLocationspawnY(),
                    playerServer.getPlotdata().getLocationspawnZ() + 0.5);
            player.teleport(location);
            player.sendMessage(MessageColor.GREEN.apply("Téléportation vers votre plot !"));
            return true;
        }

        // /plot like : aimer le plot où l'on se trouve (un par plot et par jour)
        if (args[0].equalsIgnoreCase("like") || args[0].equalsIgnoreCase("jaime")) {
            fr.kevyn.farmland.directives.plot.jaime.PlotJaime.aimer(player);
            return true;
        }

        // /plot miser <montant> : enchère du plot à la une (confirmation en retapant la commande)
        if (args[0].equalsIgnoreCase("miser")) {
            if (!requireOwnPlot(player, playerServer)) return true;
            long montant = args.length >= 2 ? fr.kevyn.farmland.directives.plot.une.UneCalc.lireMontant(args[1]) : -1;
            if (montant <= 0) {
                player.sendMessage(MessageColor.RED.apply("Usage : /plot miser <montant>  (ex. 10000 ou 10k)"));
                return true;
            }
            fr.kevyn.farmland.directives.plot.une.PlotUne.miserAvecConfirmation(player, montant);
            return true;
        }

        // /plot visit
        if (args[0].equalsIgnoreCase("visit") || args[0].equalsIgnoreCase("v")) {
            if (args.length > 1) {
                PlayerServer target = PlayerserverHashMap.getInstance().getplayerHaspMaps(args[1]);
                if (target == null || target.getPlotdata() == null) {
                    player.sendMessage(MessageColor.RED.apply("Joueur introuvable."));
                    return true;
                }

                visiterPlot(plugin, player, target);
                return true;
            }

            Inventory inventaire0 = MenuPlotVisit.createmenuplotvisit("Visiter un plot", 1, player);
            if (inventaire0 == null) {
                player.sendMessage(MessageColor.RED.apply("Erreur du côté serveur."));
                return true;
            }
            player.openInventory(inventaire0);
            return true;
        }


        // /plot buy
        if (args[0].equalsIgnoreCase("buy") || args[0].equalsIgnoreCase("b")) {
            if (!requireOwnPlot(player, playerServer)) {
                return true;
            }

            String plotWorldName = playerServer.getPlotdata().getNameWorld();
            if (plotWorldName == null || !plotWorldName.equalsIgnoreCase(player.getWorld().getName())) {
                player.sendMessage(MessageColor.RED.apply(
                        "Merci d'être sur votre plot pour effectuer cette commande"));
                return true;
            }

            Inventory inventaire0 = MenuPlotUpgrade.createmenuplotUpgrade("Agrandir le plot", 0, playerServer);
            if (inventaire0 == null) {
                player.sendMessage(MessageColor.RED.apply("Erreur du côté serveur."));
                return true;
            }
            DebugLog.debug(plugin, "[PlotBuy] menu ouvert par " + player.getName() + " : rang " + playerServer.getUpgrade()
                    + ", palier " + (playerServer.getUpgrade() / MenuPlotUpgrade.getMaxUpgrades() + 1)
                    + ", bordure enregistrée " + playerServer.getPlotdata().getWorldborder()
                    + ", bordure réelle " + (int) player.getWorld().getWorldBorder().getSize());

            player.openInventory(inventaire0);
            return true;
        }

        // /plot config
        if (args[0].equalsIgnoreCase("config") || args[0].equalsIgnoreCase("c")) {
            if (!requireOwnPlot(player, playerServer)) {
                return true;
            }

            String plotWorldName = playerServer.getPlotdata().getNameWorld();
            if (plotWorldName == null || !plotWorldName.equalsIgnoreCase(player.getWorld().getName())) {
                player.sendMessage(MessageColor.RED.apply(
                        "Merci d'être sur votre plot pour effectuer cette commande"));
                return true;
            }

            Inventory inventaireconfig = MenuPlotConfig.createmenuplotconfig("plotconfig", playerServer);
            if (inventaireconfig == null) {
                player.sendMessage(MessageColor.RED.apply("Erreur du côté serveur"));
                return true;
            }

            player.openInventory(inventaireconfig);
            return true;
        }

        // /plot setspawnpoint
        if (args[0].equalsIgnoreCase("setspawnpoint")
                || args[0].equalsIgnoreCase("setspawn")) {
            if (!requireOwnPlot(player, playerServer)) {
                return true;
            }

            String plotWorldName = playerServer.getPlotdata().getNameWorld();
            if (plotWorldName == null || !plotWorldName.equalsIgnoreCase(player.getWorld().getName())) {
                player.sendMessage(MessageColor.RED.apply(
                        "Merci d'être sur votre Plot pour effectuer cette commande"));
                return true;
            }

            playerServer.getPlotdata().setLocationspawnX(player.getLocation().getBlockX());
            playerServer.getPlotdata().setLocationspawnY(player.getLocation().getBlockY());
            playerServer.getPlotdata().setLocationspawnZ(player.getLocation().getBlockZ());
            JournalEvenements.enregistrerDetail("plot_spawn", player.getName(), "point de spawn modifié");

            player.sendMessage(MessageColor.GREEN.apply("Zone de spawn définie !"));
            return true;
        }

        player.sendMessage(MessageColor.YELLOW.apply(
                "Sous-commande inconnue. Utilise: /plot <add/unadd/trust/untrust/buy/visit/home/config/setspawnpoint>"));
        return true;
    }

    private boolean requireOwnPlot(Player player, PlayerServer playerServer) {
        if (playerServer.getPlotdata() != null) {
            return true;
        }

        player.sendMessage(MessageColor.RED.apply("Vous ne possédez pas encore de plot."));
        return false;
    }

    private String getOwnPlotName(PlayerServer playerServer) {
        String plotName = playerServer.getPlotdata().getPlotProprety();
        if (plotName == null || plotName.isBlank()) {
            plotName = playerServer.getPlotdata().getNameWorld();
        }
        return plotName;
    }

    public boolean canManagePlotAccess(Player player, PlayerServer playerServer,
            String worldName, String trust) {
        if (playerServer == null || playerServer.getPlotdata() == null
                || worldName == null || worldName.isBlank()) {
            return false;
        }

        String ownerplot = playerServer.getPlotdata().getPlotProprety();
        ArrayList<String> listtrust = playerServer.getPlotdata().getAllplottrust();

        if (ownerplot != null && ownerplot.equalsIgnoreCase(worldName)) {
            return true;
        }

        return !trust.equalsIgnoreCase("trust")
                && listtrust != null
                && listtrust.contains(worldName);
    }

    /**
     * Visite du plot de target : utilisée par /plot visit <nom> et par le menu de visite.
     * Un plot privé n'est visitable que par son propriétaire.
     * Retourne true si la téléportation est lancée (ou le plot en cours de chargement).
     */
    public static boolean visiterPlot(FarmlandMain plugin, Player player, PlayerServer target) {
        return visiterPlot(plugin, player, target, false);
    }

    /**
     * ignorerPrive : visite admin (/plotadmin v), le plot privé est visitable et la visite
     * est notée dans le journal. Ne donne aucun droit de construire.
     */
    public static boolean visiterPlot(FarmlandMain plugin, Player player, PlayerServer target, boolean ignorerPrive) {
        if (target == null || target.getPlotdata() == null) {
            player.sendMessage(MessageColor.RED.apply("Erreur : plot introuvable !"));
            return false;
        }

        String plotName = target.getPlotdata().getPlotProprety();
        if (plotName == null || plotName.isBlank()) {
            player.sendMessage(MessageColor.RED.apply("Erreur : nom du plot introuvable."));
            return false;
        }

        if (target.getPlotdata().getPrivateplot()
                && !target.getUuid().equals(player.getUniqueId())) {
            if (!ignorerPrive) {
                player.sendMessage(MessageColor.RED.apply("Ce plot est privé !"));
                return false;
            }
            JournalEvenements.enregistrer("plotadmin_visite", player.getName(), "plot de " + target.getName() + " (privé)");
            player.sendMessage(MessageColor.GRAY.apply("Visite admin d'un plot privé (notée dans le journal)."));
        }

        World targetPlotWorld = Plot.getWorldforname(plotName);

        if (targetPlotWorld == null) {
            player.sendMessage(MessageColor.GRAY.apply("Chargement du plot en cours..."));
            try {
                new Plot(UUID.fromString(plotName), plugin);
            } catch (IllegalArgumentException e) {
                player.sendMessage(MessageColor.RED.apply("Erreur : identifiant du plot invalide."));
                return false;
            }

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                World loaded = Plot.getWorldforname(plotName);
                if (loaded == null) {
                    player.sendMessage(MessageColor.RED.apply(
                            "Erreur : impossible de charger le plot !"));
                    return;
                }
                teleportSafe(plugin, player, target, loaded);
            }, 60L);
            return true;
        }

        teleportSafe(plugin, player, target, targetPlotWorld);
        return true;
    }

    private static void teleportSafe(FarmlandMain plugin, Player player, PlayerServer target, World world) {
        if (target == null || target.getPlotdata() == null || world == null) {
            player.sendMessage(MessageColor.RED.apply("Erreur : données du plot introuvables."));
            return;
        }

        int spawnX = target.getPlotdata().getLocationspawnX();
        int spawnY = target.getPlotdata().getLocationspawnY();
        int spawnZ = target.getPlotdata().getLocationspawnZ();

        int tx = (spawnX == 0 && spawnY == 0 && spawnZ == 0) ? 0 : spawnX;
        int tz = (spawnX == 0 && spawnY == 0 && spawnZ == 0) ? 0 : spawnZ;
        int ty = (spawnX == 0 && spawnY == 0 && spawnZ == 0) ? 64 : spawnY;

        world.loadChunk(tx >> 4, tz >> 4, true);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            int highY = world.getHighestBlockYAt(tx, tz);
            // Colonne vide (aucun bloc) : on vise y=64. Sinon on garde le vrai sol,
            // même très bas : les mondes de plot sont plats, sol vers y=-61.
            if (highY <= world.getMinHeight()) {
                highY = 64;
            }

            int startY = Math.max(ty, highY);
            Location safe = null;

            for (int y = startY; y <= world.getMaxHeight() - 2; y++) {
                if (!world.getBlockAt(tx, y, tz).getType().isSolid()
                        && !world.getBlockAt(tx, y + 1, tz).getType().isSolid()
                        && world.getBlockAt(tx, y - 1, tz).getType().isSolid()) {
                    safe = new Location(world, tx + 0.5, y, tz + 0.5);
                    break;
                }
            }

            if (safe == null) {
                safe = new Location(world, tx + 0.5, highY + 1, tz + 0.5);
            }

            player.teleport(safe);

            String targetName = target.getName() != null ? target.getName() : "ce joueur";
            player.sendMessage(MessageColor.GREEN.apply(
                    "Téléportation vers le plot de " + targetName));
            fr.kevyn.farmland.directives.plot.jaime.PlotJaime.proposerJaime(player, target);
        }, 10L);
    }

    public boolean isNotAddedToPlot(Player player, PlayerServer playerServer, String plotName) {
        if (playerServer == null || playerServer.getPlotdata() == null || plotName == null) {
            return false;
        }

        String ownerPlot = playerServer.getPlotdata().getPlotProprety();
        ArrayList<String> listadd = playerServer.getPlotdata().getAllplotadd();

        if (ownerPlot != null && ownerPlot.equals(plotName)) {
            return false;
        }

        return listadd == null || !listadd.contains(plotName);
    }

    public boolean isNotTrustedOnPlot(Player player, PlayerServer playerServer, String plotName) {
        if (playerServer == null || playerServer.getPlotdata() == null || plotName == null) {
            return false;
        }

        String ownerPlot = playerServer.getPlotdata().getPlotProprety();
        ArrayList<String> listtrust = playerServer.getPlotdata().getAllplottrust();

        if (ownerPlot != null && ownerPlot.equals(plotName)) {
            return false;
        }

        return listtrust == null || !listtrust.contains(plotName);
    }
}
