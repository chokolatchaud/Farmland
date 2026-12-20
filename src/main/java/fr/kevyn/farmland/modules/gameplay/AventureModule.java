package fr.kevyn.farmland.modules.gameplay;

import fr.kevyn.farmland.FarmlandMain;
import fr.kevyn.farmland.directives.gameplay.aventure.Aventure;
import fr.kevyn.farmland.directives.gameplay.aventure.AventureAdminCommand;
import fr.kevyn.farmland.directives.gameplay.aventure.AventureCommand;
import fr.kevyn.farmland.directives.gameplay.aventure.AventureListener;
import fr.kevyn.farmland.directives.gameplay.aventure.cadeau.PageCadeau;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.Carnet;
import fr.kevyn.farmland.directives.gameplay.aventure.carnet.PageCarnet;
import fr.kevyn.farmland.directives.gameplay.aventure.commandes.PageCommandes;
import fr.kevyn.farmland.directives.gameplay.aventure.compagnons.Compagnons;
import fr.kevyn.farmland.directives.gameplay.aventure.compagnons.PageCompagnons;
import fr.kevyn.farmland.directives.gameplay.aventure.debut.DebutGuide;
import fr.kevyn.farmland.directives.gameplay.aventure.heuredoree.HeureDoree;
import fr.kevyn.farmland.directives.gameplay.aventure.heuredoree.HeureDoreeCommand;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;

/**
 * Aventure (/aventure) : carnet de trouvailles, compagnons, commandes des villageois,
 * cadeau du jour, heure dorée et début de partie guidé. Chaque activité se coupe dans config.yml (section aventure).
 */
public final class AventureModule {

    private static final long SAUVEGARDE_TICKS = 20L * 120; // 2 minutes

    private final FarmlandMain plugin;

    public AventureModule(FarmlandMain plugin) {
        this.plugin = plugin;
    }

    public void register() {
        Aventure.init(plugin);
        PluginManager evenements = plugin.getServer().getPluginManager();
        evenements.registerEvents(new AventureListener(), plugin);

        if (Aventure.active("carnet")) {
            Carnet.activer();
            Aventure.ajouterPage(new PageCarnet());
        }
        if (Aventure.active("compagnons")) {
            Compagnons.activer();
            Aventure.ajouterPage(new PageCompagnons());
            evenements.registerEvents(new Compagnons(), plugin);
        }
        if (Aventure.active("commandes")) Aventure.ajouterPage(new PageCommandes());
        if (Aventure.active("cadeau")) {
            PageCadeau cadeau = new PageCadeau();
            Aventure.ajouterPage(cadeau);
            evenements.registerEvents(cadeau, plugin);
        }
        if (Aventure.active("heure-doree")) HeureDoree.activer();
        if (Aventure.active("debut-guide")) {
            DebutGuide.activer();
            evenements.registerEvents(new DebutGuide(), plugin);
        }

        plugin.getCommand("aventure").setExecutor(new AventureCommand(null));
        for (String page : new String[] {"carnet", "compagnon", "commandes", "cadeau"}) {
            plugin.getCommand(page).setExecutor(new AventureCommand(page));
        }
        plugin.getCommand("heuredoree").setExecutor(new HeureDoreeCommand());
        plugin.getCommand("aventureadmin").setExecutor(new AventureAdminCommand());

        Bukkit.getScheduler().runTaskTimer(plugin, Aventure::sauvegarderSiModifie, SAUVEGARDE_TICKS, SAUVEGARDE_TICKS);
        plugin.getLogger().info("[Aventure] Module Aventure activé");
    }

    /** À l'arrêt du serveur (ne lève jamais d'erreur). */
    public static void arreter() {
        HeureDoree.arreter();
        DebutGuide.arreter();
        Compagnons.retirerTous();
        Aventure.sauvegarderMaintenant();
    }
}
