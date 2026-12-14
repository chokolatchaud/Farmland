package fr.kevyn.farmland.persistance;

import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Rangement des fichiers de plugins/Farmland en sous-dossiers.
 * config.yml et rewards.yml restent à la racine (réglages), players/ et regions/ ne bougent pas.
 * Seul l'emplacement change : noms et contenus des fichiers sont identiques.
 */
public final class DossiersDonnees {

    public static final String JOURNAL = "journal";
    public static final String BATEAU = "bateau";
    public static final String HOLOGRAMMES = "hologrammes";
    public static final String MARCHE = "marche";
    public static final String PLOTS = "plots";
    public static final String GAMEPLAY = "gameplay";

    /** Ancien fichier de la racine -> sous-dossier où il est rangé. */
    static final Map<String, String> RANGEMENT = new LinkedHashMap<>();
    static {
        RANGEMENT.put("boat_times.json", BATEAU);
        RANGEMENT.put("boat_daily_times.json", BATEAU);
        RANGEMENT.put("boat_daily_lastreset.txt", BATEAU);
        RANGEMENT.put("holograms.json", HOLOGRAMMES);
        RANGEMENT.put("leaderboard_holograms.json", HOLOGRAMMES);
        RANGEMENT.put("guide_holograms.json", HOLOGRAMMES);
        RANGEMENT.put("boat_hologram.json", HOLOGRAMMES);
        RANGEMENT.put("market_history.json", MARCHE);
        RANGEMENT.put("plot_jaime.json", PLOTS);
        RANGEMENT.put("plot_une.json", PLOTS);
        RANGEMENT.put("missions.json", GAMEPLAY);
        RANGEMENT.put("titres.json", GAMEPLAY);
        RANGEMENT.put("pendingvotes.yml", GAMEPLAY);
    }

    /** Journal du jour et archives evenements-AAAA-MM-JJ.log. */
    private static final Pattern JOURNAL_FICHIER = Pattern.compile("^evenements(-\\d{4}-\\d{2}-\\d{2})?\\.log$");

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

    /** Sous-dossier d'un ancien fichier de la racine, ou null s'il reste à la racine. */
    static String sousDossierDe(String nom) {
        if (JOURNAL_FICHIER.matcher(nom).matches()) {
            return JOURNAL;
        }
        return RANGEMENT.get(nom);
    }

    /**
     * Range les anciens fichiers de la racine dans leur sous-dossier. Rien n'est supprimé :
     * si le fichier existe déjà dans le sous-dossier, l'ancien reste à la racine.
     * Ne lève jamais d'erreur. Retourne une ligne par fichier traité, pour la console.
     */
    public static List<String> migrer(File racine) {
        List<String> lignes = new ArrayList<>();
        File[] fichiers = racine.listFiles(File::isFile);
        if (fichiers == null) {
            return lignes;
        }
        for (File ancien : fichiers) {
            String sousDossier = sousDossierDe(ancien.getName());
            if (sousDossier == null) {
                continue;
            }
            File nouveau = new File(dossier(racine, sousDossier), ancien.getName());
            if (nouveau.exists()) {
                lignes.add(ancien.getName() + " : déjà présent dans " + sousDossier + "/, ancien fichier laissé à la racine");
                continue;
            }
            try {
                Files.move(ancien.toPath(), nouveau.toPath());
                lignes.add(ancien.getName() + " -> " + sousDossier + "/");
            } catch (IOException | RuntimeException e) {
                lignes.add(ancien.getName() + " : déplacement impossible (" + e.getClass().getSimpleName() + "), laissé à la racine");
            }
        }
        return lignes;
    }
}
