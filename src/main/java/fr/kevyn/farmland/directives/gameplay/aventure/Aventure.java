package fr.kevyn.farmland.directives.gameplay.aventure;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import fr.kevyn.farmland.directives.infrastructure.JobType;
import fr.kevyn.farmland.directives.infrastructure.journal.JournalEvenements;
import fr.kevyn.farmland.directives.marché.calcul.MarketCalc;
import fr.kevyn.farmland.doonees.joueurs.PlayerServer;
import fr.kevyn.farmland.doonees.joueurs.PlayerserverHashMap;
import fr.kevyn.farmland.persistance.DossiersDonnees;
import fr.kevyn.farmland.persistance.EcritureAtomique;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Socle de l'Aventure : données des joueurs (aventure.json), pages du menu et versements.
 * Chaque nouveauté (carnet, compagnons, commandes, cadeau) ajoute sa page avec ajouterPage().
 *
 * Tout se passe sur le fil principal, sauf l'écriture du fichier.
 */
public final class Aventure {

    private static final String FICHIER = "aventure.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type TYPE_FICHIER = new TypeToken<Map<String, DonneesAventure>>() { }.getType();

    private static JavaPlugin plugin;
    private static final Map<UUID, DonneesAventure> joueurs = new HashMap<>();
    private static final Map<String, PageAventure> pages = new LinkedHashMap<>();
    private static boolean modifie;

    // Une écriture en retard ne remplace jamais une plus récente.
    private static long numero;
    private static long dernierEcrit;

    private Aventure() {
    }

    public static void init(JavaPlugin p) {
        plugin = p;
        pages.clear();
        charger();
    }

    /** Une nouveauté est active sauf si config.yml dit aventure.<nom>: false. */
    public static boolean active(String nom) {
        return plugin != null && plugin.getConfig().getBoolean("aventure." + nom, true);
    }

    public static JavaPlugin getPlugin() { return plugin; }

    // ===== Pages du menu =====

    public static void ajouterPage(PageAventure page) { pages.put(page.id(), page); }

    public static PageAventure page(String id) { return pages.get(id); }

    public static Iterable<PageAventure> pages() { return pages.values(); }

    // ===== Données =====

    public static DonneesAventure donnees(UUID joueur) {
        return joueurs.computeIfAbsent(joueur, k -> new DonneesAventure());
    }

    public static void marquerModifie() { modifie = true; }

    /** Efface les données Aventure d'un joueur (admin, pour tester). */
    public static void effacer(UUID joueur) {
        joueurs.remove(joueur);
        sauvegarderPlusTard();
    }

    /** Verse le montant (sans jamais faire déborder le solde) et le note dans le journal. */
    public static int verser(Player joueur, int montant, String type, String raison) {
        PlayerServer ps = PlayerserverHashMap.getInstance().getplayerHaspMaps(joueur.getUniqueId());
        if (ps == null || montant <= 0) return 0;
        int verse = (int) Math.min(montant, (long) Integer.MAX_VALUE - Math.max(0, ps.getMoney()));
        ps.setMoney(ps.getMoney() + verse);
        JournalEvenements.enregistrer(type, joueur.getName(), raison + " +" + verse + " $FB, solde " + ps.getMoney() + " $FB");
        return verse;
    }

    // ===== Métiers =====

    public static String metierMarche(JobType job) {
        return switch (job) {
            case MINEUR -> MarketCalc.MINEUR;
            case FARMEUR -> MarketCalc.FARMEUR;
            case PECHEUR -> MarketCalc.PECHEUR;
            case AGRICULTEUR -> MarketCalc.AGRICULTEUR;
            case TUEUR -> MarketCalc.TUEUR;
        };
    }

    public static String nom(JobType job) { return MarketCalc.nomAffiche(metierMarche(job)); }

    // ===== Fichier aventure.json =====

    private static void charger() {
        joueurs.clear();
        File fichier = DossiersDonnees.fichier(plugin, DossiersDonnees.GAMEPLAY, FICHIER);
        if (!fichier.exists()) return;
        try {
            Map<String, DonneesAventure> lu = GSON.fromJson(Files.readString(fichier.toPath(), StandardCharsets.UTF_8), TYPE_FICHIER);
            if (lu == null) return;
            for (Map.Entry<String, DonneesAventure> e : lu.entrySet()) {
                if (e.getValue() == null) continue;
                e.getValue().reparer();
                try {
                    joueurs.put(UUID.fromString(e.getKey()), e.getValue());
                } catch (IllegalArgumentException ignore) {
                    // clé illisible : entrée ignorée
                }
            }
        } catch (IOException | JsonParseException e) {
            // Fichier illisible : mis de côté (jamais écrasé), les données restent récupérables à la main.
            joueurs.clear();
            File copie = new File(fichier.getParentFile(), FICHIER + ".illisible-" + System.currentTimeMillis());
            boolean garde = fichier.renameTo(copie);
            plugin.getLogger().log(Level.SEVERE, "[Aventure] Lecture de " + FICHIER + " impossible"
                    + (garde ? ", fichier gardé sous " + copie.getName() : ""), e);
        }
    }

    private static String contenu() {
        Map<String, DonneesAventure> aEcrire = new HashMap<>();
        for (Map.Entry<UUID, DonneesAventure> e : joueurs.entrySet()) aEcrire.put(e.getKey().toString(), e.getValue());
        modifie = false;
        return GSON.toJson(aEcrire, TYPE_FICHIER);
    }

    /** Toutes les 2 minutes : n'écrit que s'il y a eu du changement. */
    public static void sauvegarderSiModifie() {
        if (plugin != null && modifie) sauvegarderPlusTard();
    }

    public static void sauvegarderPlusTard() {
        if (plugin == null) return;
        String json = contenu();
        long n = ++numero;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> ecrire(json, n));
    }

    /** À l'arrêt du serveur : écriture immédiate. */
    public static void sauvegarderMaintenant() {
        if (plugin == null) return;
        ecrire(contenu(), ++numero);
    }

    private static synchronized void ecrire(String json, long n) {
        if (n <= dernierEcrit) return;
        try {
            EcritureAtomique.ecrire(DossiersDonnees.fichier(plugin, DossiersDonnees.GAMEPLAY, FICHIER).toPath(), json);
            dernierEcrit = n;
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "[Aventure] Écriture de " + FICHIER + " impossible", e);
        }
    }
}
