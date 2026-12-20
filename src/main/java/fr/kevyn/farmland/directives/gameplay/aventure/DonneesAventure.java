package fr.kevyn.farmland.directives.gameplay.aventure;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Données « Aventure » d'un joueur (enregistrées dans gameplay/aventure.json).
 * Séparées du fichier joueur : son format ne change pas.
 * Les noms enregistrés sont ceux des constantes (Trouvaille, Compagnon, JobType) : ne jamais les renommer.
 */
public class DonneesAventure {

    // Carnet
    public Map<String, Integer> trouvailles = new TreeMap<>();
    public Set<String> pagesPayees = new HashSet<>();

    // Compagnons
    public Set<String> compagnonsAchetes = new HashSet<>();
    public String compagnonActif;

    // Commandes des villageois
    public String jourCommandes;
    public Set<Integer> commandesLivrees = new HashSet<>();

    // Cadeau du jour
    public String dernierCadeau;
    public int serieCadeau;

    // Début de partie guidé : null = pas concerné (joueur d'avant), 5 = fini
    public Integer debutEtape;
    public int debutJetons;
    public boolean debutVendu;
    public int debutAgrandissements; // agrandissements déjà achetés au départ

    /** Remet les listes manquantes d'un fichier ancien ou modifié à la main. */
    void reparer() {
        if (trouvailles == null) trouvailles = new TreeMap<>();
        trouvailles.values().removeIf(n -> n == null || n <= 0);
        if (pagesPayees == null) pagesPayees = new HashSet<>();
        if (compagnonsAchetes == null) compagnonsAchetes = new HashSet<>();
        if (commandesLivrees == null) commandesLivrees = new HashSet<>();
    }
}
