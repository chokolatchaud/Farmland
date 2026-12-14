package fr.kevyn.farmland;

import fr.kevyn.farmland.directives.administration.messagediscord;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import java.util.logging.Level;
import fr.kevyn.farmland.directives.gameplay.evenement.JoinAndleaveEvent;
import fr.kevyn.farmland.infrastructure.ModuleLoader;
import fr.kevyn.farmland.persistance.DossiersDonnees;
import fr.kevyn.farmland.persistance.joueurs.PlayerSave;
import org.bukkit.plugin.java.JavaPlugin;

public final class FarmlandMain extends JavaPlugin {







    @Override
    public void onEnable() {
        getLogger().info("----- Plugin activé -----");
        saveDefaultConfig();
        rangerFichiers();
        getServer().getPluginManager().registerEvents(new JoinAndleaveEvent(this), this);
        messagediscord.init(this);
        if (!loadPlayerData()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        messagediscord.sendmessage("Le plugin vient de s'allumer", "statut");
        ModuleLoader.load(this);
    }

    /**
     * Migration : déplace les anciens fichiers de la racine de plugins/Farmland dans
     * leurs sous-dossiers (DossiersDonnees), avant que les modules ne les lisent.
     */
    private void rangerFichiers() {
        for (String ligne : DossiersDonnees.migrer(getDataFolder())) {
            getLogger().info("[Rangement] " + ligne);
        }
    }

    /**
     * Charge les données joueurs avant tout module dépendant de PlayerServer.
     */
    private boolean loadPlayerData() {
        try {
            PlayerSave.verifyallPlayerSaves(this);
            PlayerSave.LoadPlayerserverFile(this);
            return true;
        } catch (Exception e) {
            getLogger().log(Level.SEVERE,
                    "ERREUR CRITIQUE lors du chargement des fichiers joueurs !", e);
            return false;
        }
    }

    @Override
    public void onDisable() {
        JournalEvenements.arreter(); // écrit les derniers événements (ne lève jamais d'erreur)
        fr.kevyn.farmland.directives.gameplay.missions.Missions.sauvegarderMaintenant(); // ne lève jamais d'erreur
        fr.kevyn.farmland.directives.plot.jaime.PlotJaime.sauvegarderMaintenant(); // ne lève jamais d'erreur
        fr.kevyn.farmland.directives.cosmetic.titres.Titres.sauvegarderMaintenant(); // ne lève jamais d'erreur
        fr.kevyn.farmland.directives.plot.une.PlotUne.sauvegarderMaintenant(); // ne lève jamais d'erreur
        try {
            PlayerSave.verifyallPlayerSaves(this);
            PlayerSave.saveAllPlayerServerFile(this);

            getLogger().info("----- Plugin désactivé -----");
            messagediscord.sendmessage("Le plugin vient de s'éteindre", "statut");
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Erreur lors de la sauvegarde finale !", e);
        }
    }
}
