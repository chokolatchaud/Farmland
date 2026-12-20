package fr.kevyn.farmland.directives.gameplay.aventure.compagnons;

import fr.kevyn.farmland.directives.infrastructure.JobType;

import java.util.Locale;

/**
 * Compagnons : 5 gagnés avec une page de carnet, 2 à acheter, 1 pour le carnet entier.
 * Le nom de la constante est enregistré dans aventure.json : ne jamais le renommer.
 * Modèles 3D : models_3d/compagnon_<nom en minuscules>.json du resource pack.
 */
public enum Compagnon {

    TAUPE("Taupe casquée", JobType.MINEUR, 0),
    ABEILLE("Abeille des champs", JobType.FARMEUR, 0),
    LOUTRE("Loutre curieuse", JobType.PECHEUR, 0),
    MOUTON("Mouton à clochette", JobType.AGRICULTEUR, 0),
    CHAUVE_SOURIS("Chauve-souris", JobType.TUEUR, 0),
    GRENOUILLE("Grenouille", null, 15_000),
    RENARD("Renard roux", null, 50_000),
    DRAGONNET("Dragonnet", null, 0);

    private final String nom;
    private final JobType metier;
    private final int prix;

    Compagnon(String nom, JobType metier, int prix) {
        this.nom = nom;
        this.metier = metier;
        this.prix = prix;
    }

    public String getNom() { return nom; }

    /** Métier dont la page complète débloque ce compagnon, ou null. */
    public JobType getMetier() { return metier; }

    /** Prix en $FB, ou 0 s'il ne s'achète pas. */
    public int getPrix() { return prix; }

    public String getModele() { return "compagnon_" + name().toLowerCase(Locale.ROOT); }

    /** Bonus de chance de trouvaille quand ce compagnon suit le joueur (0.2 = +20 %). */
    public double bonus(JobType job) {
        if (this == DRAGONNET) return 0.20;
        if (metier != null) return metier == job ? 0.20 : 0;
        return 0.05;
    }

    public static Compagnon depuisNom(String nom) {
        if (nom == null) return null;
        try {
            return valueOf(nom);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
