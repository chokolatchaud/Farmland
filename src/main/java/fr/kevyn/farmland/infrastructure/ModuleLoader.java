package fr.kevyn.farmland.infrastructure;

import org.bukkit.Bukkit;
import fr.kevyn.farmland.modules.coeur.JournalModule;

import fr.kevyn.farmland.FarmlandMain;
import fr.kevyn.farmland.modules.gameplay.GameModule;
import fr.kevyn.farmland.modules.moderation.ModerationModule;
import fr.kevyn.farmland.modules.gameplay.MetierModule;
import fr.kevyn.farmland.modules.monde.PlotModule;
import fr.kevyn.farmland.modules.coeur.PlaceholderModule;
import fr.kevyn.farmland.modules.coeur.SaveModule;
import fr.kevyn.farmland.modules.monde.SecureWorldEditModule;


/**
 * Centralise le chargement des modules du plugin.
 */
public final class ModuleLoader {

    /**
     * Les modules sont chargés une seconde après l'activation de base.
     * Les données joueurs sont déjà disponibles à ce moment-là.
     */
    private static final long LOAD_DELAY_TICKS = 20L;

    private ModuleLoader() {
    }

    public static void load(FarmlandMain plugin) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            loadJournal(plugin);
            loadModeration(plugin);
            loadPlot(plugin);
            loadPlaceholder(plugin);
            loadSave(plugin);
            loadGame(plugin);
            loadSecureWorldEdit(plugin);

            loadMetier(plugin);
            loadGuide(plugin);
            loadMissions(plugin);
            loadPlotJaime(plugin);
            loadBoutique(plugin);
            loadAventure(plugin);
        }, LOAD_DELAY_TICKS);
    }

    private static void loadJournal(FarmlandMain plugin) {
        new JournalModule(plugin).register();
    }

    private static void loadModeration(FarmlandMain plugin) {
        new ModerationModule(plugin).register();
    }

    private static void loadPlot(FarmlandMain plugin) {
        new PlotModule(plugin).register();
    }

    private static void loadPlaceholder(FarmlandMain plugin) {
        new PlaceholderModule(plugin).register();
    }

    private static void loadSave(FarmlandMain plugin) {
        new SaveModule(plugin).register();
    }

    private static void loadGame(FarmlandMain plugin) {
        new GameModule(plugin).register();
    }

    private static void loadSecureWorldEdit(FarmlandMain plugin) {
        new SecureWorldEditModule(plugin).register();
    }

    private static void loadMetier(FarmlandMain plugin) {
        new MetierModule(plugin).register();
    }

    private static void loadGuide(FarmlandMain plugin) {
        new fr.kevyn.farmland.modules.gameplay.GuideModule(plugin).register();
    }

    private static void loadBoutique(FarmlandMain plugin) {
        new fr.kevyn.farmland.modules.gameplay.BoutiqueModule(plugin).register();
    }

    private static void loadAventure(FarmlandMain plugin) {
        new fr.kevyn.farmland.modules.gameplay.AventureModule(plugin).register();
    }

    private static void loadPlotJaime(FarmlandMain plugin) {
        new fr.kevyn.farmland.modules.monde.PlotJaimeModule(plugin).register();
    }

    private static void loadMissions(FarmlandMain plugin) {
        new fr.kevyn.farmland.modules.gameplay.MissionsModule(plugin).register();
    }
}
