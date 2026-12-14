package fr.kevyn.farmland.persistance;

import org.bukkit.plugin.Plugin;

import java.io.File;

/**
 * Rangement des fichiers de plugins/Farmland en sous-dossiers.
 * config.yml et rewards.yml restent à la racine (réglages), players/ et regions/ ne bougent pas.
 *
 * - journal/ : evenements.log et archives
 * - bateau/ : boat_times.json, boat_daily_times.json, boat_daily_lastreset.txt
 * - hologrammes/ : holograms.json, leaderboard_holograms.json, guide_holograms.json, boat_hologram.json
 * - marche/ : market_history.json
 * - plots/ : plot_jaime.json, plot_une.json
 * - gameplay/ : missions.json, titres.json, pendingvotes.yml
 *
 * La migration depuis l'ancien rangement (tout à la racine) a été retirée :
 * ce jar suppose que les fichiers sont déjà rangés.
 */
public final class DossiersDonnees {

    public static final String JOURNAL = "journal";
    public static final String BATEAU = "bateau";
    public static final String HOLOGRAMMES = "hologrammes";
    public static final String MARCHE = "marche";
    public static final String PLOTS = "plots";
    public static final String GAMEPLAY = "gameplay";

    private DossiersDonnees() {
    }

    /** Sous-dossier de plugins/Farmland, créé s'il n'existe pas. */
    public static File dossier(File racine, String sousDossier) {
        File dossier = new File(racine, sousDossier);
        dossier.mkdirs();
        return dossier;
    }

    public static File dossier(Plugin plugin, String sousDossier) {
        return dossier(plugin.getDataFolder(), sousDossier);
    }

    /** Fichier rangé : plugins/Farmland/<sousDossier>/<nom>. */
    public static File fichier(Plugin plugin, String sousDossier, String nom) {
        return new File(dossier(plugin, sousDossier), nom);
    }
}
