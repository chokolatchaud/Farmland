package fr.kevyn.farmland.directives.gameplay.evenement;

import fr.kevyn.farmland.directives.administration.messagediscord;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.FarmlandMain;
import fr.kevyn.farmland.directives.infrastructure.MessageColor;
import fr.kevyn.farmland.directives.gameplay.aventure.debut.DebutGuide;
import fr.kevyn.farmland.directives.gameplay.chat.ChatListener;
import fr.kevyn.farmland.directives.marché.commands.BuyCommands;
import fr.kevyn.farmland.directives.plot.gestion.Meteo;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import fr.kevyn.farmland.persistance.joueurs.PlayerSave;
import fr.kevyn.farmland.directives.plot.gestion.Plot;
import fr.kevyn.farmland.doonees.plots.PlotData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;

/**
 * Gère l'entrée et la sortie des joueurs ainsi que l'initialisation de leur plot.
 */
public final class JoinAndleaveEvent implements Listener {

    private static final long PLOT_CREATION_DELAY = 40L;
    private static final long WORLD_RELOAD_DELAY = 20L;
    private static final long WORLD_BORDER_UPDATE_DELAY = WORLD_RELOAD_DELAY;
    private static final long WORLD_EDIT_RESTORE_DELAY = 5L;
    private final FarmlandMain plugin;

    public JoinAndleaveEvent(FarmlandMain plugin) {
        this.plugin = plugin;
    }

    /**
     * Bannissement vérifié AVANT l'entrée sur le serveur : le banni ne rejoint jamais le monde.
     * (Le contrôle dans onPlayerJoin reste en sécurité.)
     */
    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        PlayerServer playerServer = PlayerserverHashMap.getInstance()
                .getplayerHaspMaps(event.getPlayer().getUniqueId());
        if (playerServer != null && playerServer.getBan()) {
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED, messageBan(playerServer));
        }
    }

    /** Message de bannissement, couleurs converties (avant : « &c » affiché en clair). */
    static String messageBan(PlayerServer playerServer) {
        return MessageColor.RED.apply("Vous êtes banni définitivement !")
                + "\n" + MessageColor.GRAY.apply("Raison : " + playerServer.getRaison());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage("");
        PlayerServer playerServer = PlayerserverHashMap.getInstance()
                .getplayerHaspMaps(event.getPlayer().getUniqueId());

        // ✅ Vérif ban
        if (playerServer != null && playerServer.getBan()) {
            event.getPlayer().kickPlayer(messageBan(playerServer));
            return;
        }

        if (playerServer == null) {
            // ===== NOUVEAU JOUEUR =====
            event.getPlayer().sendMessage(MessageColor.YELLOW.apply("Bienvenue Sur Farmland"));
            String messageBienvenue = MessageColor.LIGHT_PURPLE.apply("&eBienvenue à " + event.getPlayer().getName() + " Sur FarmLand !!!");
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.sendMessage(messageBienvenue);
            }

            PlotData plotData = new PlotData(
                event.getPlayer().getUniqueId().toString(),
                new ArrayList<>(), new ArrayList<>(),
                event.getPlayer().getUniqueId().toString(),
                50, 0, Meteo.TIMETRUE, Meteo.DAY, Meteo.RAINSTOP
            );
            
            PlayerServer newPlayerServer = new PlayerServer(
                event.getPlayer().getUniqueId(), event.getPlayer().getName(),
                false, false, "", 0, plotData, 0, "joueur", 0
            );

            if (newPlayerServer.getUuid() == null || newPlayerServer.getName() == null) {
                event.getPlayer().kickPlayer("Erreur de Sécurité, veuillez tenter une reconnexion.");
                plugin.getLogger().warning("Player " + event.getPlayer().getUniqueId() + " kick : SavePlayer incomplet.");
                messagediscord.sendmessage("Joueur kick pour cause newplayer... == null @everyone", "statut", true); // alerte voulue : notifie tout le monde
                return;
            }
            PlayerSave.saveOnePlayerServerFile(plugin, newPlayerServer);
            JournalEvenements.enregistrer("plot_creation", newPlayerServer.getName(), "nouveau joueur, bordure " + plotData.getWorldborder());
            messagediscord.sendmessage("Nouveau joueur " + newPlayerServer.getName() + " a rejoint", "statut");

            ChatListener.updateTab(event.getPlayer());
            DebutGuide.nouveauJoueur(event.getPlayer());

            // ✅ Création du plot uniquement
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                new Plot(event.getPlayer().getUniqueId(), plugin);
            }, PLOT_CREATION_DELAY);

        } else {
            // ===== JOUEUR EXISTANT =====
            if (!event.getPlayer().getUniqueId().toString().equalsIgnoreCase(playerServer.getUuid().toString())) {
                event.getPlayer().kickPlayer("Erreur 23 Rapprocher vous d'un modérateur");
                messagediscord.sendmessage(event.getPlayer().getName() + " Erreur 23", "statut");
                return;
            }

            String playerName = event.getPlayer().getName();
            if (playerServer.getName() == null
                    || !playerServer.getName().equalsIgnoreCase(playerName)) {
                playerServer.setName(playerName);
                PlayerSave.saveOnePlayerServerFile(plugin, playerServer);
            }

            if (!playerServer.getLastjoin()) {
                playerServer.setLastjoin(true);
            }

            event.getPlayer().sendMessage(MessageColor.GRAY.apply("Données bien synchronisées"));

            messagediscord.sendmessage("[" + playerServer.getGrade() + "]: " + playerServer.getName() + " est revenu", "statut");
            LuckpermGrade.updateGrade(event.getPlayer());
            ChatListener.updateTab(event.getPlayer());

            // Synchroniser WorldEdit à chaque reconnexion : restauration si actif,
            // nettoyage LuckPerms si le temps a expiré pendant un redémarrage/offline.
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                BuyCommands.restoreAttachment(event.getPlayer(), playerServer, plugin);
            }, WORLD_EDIT_RESTORE_DELAY);

            // ✅ Création du plot + application de la bordure après chargement
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                new Plot(event.getPlayer().getUniqueId(), plugin);
                // Appliquer la bordure après que le monde soit chargé
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(event.getPlayer().getUniqueId());
                    if (ps != null && ps.getPlotdata() != null) {
                        String worldName = ps.getPlotdata().getNameWorld();
                        org.bukkit.World plotWorld = Bukkit.getWorld(worldName);
                        if (plotWorld != null) {
                            plotWorld.getWorldBorder().setSize(ps.getPlotdata().getWorldborder());
                        }
                    }
                }, WORLD_BORDER_UPDATE_DELAY);
            }, PLOT_CREATION_DELAY);
        }


    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        PlayerServer playerServer = PlayerserverHashMap.getInstance()
                .getplayerHaspMaps(event.getPlayer().getUniqueId());
        if (playerServer != null) {
            if (playerServer.getPlotdata() != null) {
                playerServer.getPlotdata().setAllplotadd(new ArrayList<String>());
            }
            // JSON préparé maintenant (fil principal), fichier écrit en arrière-plan
            PlayerSave.saveOnePlayerServerFileAsync(plugin, playerServer);
        }
        // Nettoyer l'attachment WorldEdit à la déconnexion
        BuyCommands.removeAttachment(event.getPlayer().getUniqueId());
        
        // pousse le statut du serveur vers farm-land.fr

        
        event.setQuitMessage("");
    }
}