package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

import fr.kevyn.farmland.directives.infrastructure.JobType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Les 25 trouvailles du carnet : 5 par métier (2 communes, 1 rare, 1 épique, 1 légendaire).
 * Le nom de la constante est enregistré dans aventure.json : ne jamais le renommer.
 * Images : textures_2d/trouvaille_<nom en minuscules>.png du resource pack.
 */
public enum Trouvaille {

    PEPITE_BRUTE(JobType.MINEUR, Rarete.COMMUNE, "Pépite brute", "Le générateur en cache plus qu'on ne croit."),
    FOSSILE(JobType.MINEUR, Rarete.COMMUNE, "Fossile enroulé", "Il dormait là bien avant ton plot."),
    GEODE(JobType.MINEUR, Rarete.RARE, "Géode fendue", "Grise dehors, violette dedans."),
    LANTERNE(JobType.MINEUR, Rarete.EPIQUE, "Lanterne du premier mineur", "Elle brûle encore. Personne ne sait pourquoi."),
    COEUR_MONTAGNE(JobType.MINEUR, Rarete.LEGENDAIRE, "Cœur de la montagne", "Pose ta main dessus : il bat."),

    CAROTTE_JUMELLE(JobType.FARMEUR, Rarete.COMMUNE, "Carotte jumelle", "Deux pour le prix d'une."),
    TREFLE(JobType.FARMEUR, Rarete.COMMUNE, "Trèfle à quatre feuilles", "La chance se récolte aussi."),
    BLE_BLEU(JobType.FARMEUR, Rarete.RARE, "Blé bleu", "Le pain sera... original."),
    CITROUILLE_CRISTAL(JobType.FARMEUR, Rarete.EPIQUE, "Citrouille de cristal", "Surtout, ne la laisse pas tomber."),
    PREMIERE_GRAINE(JobType.FARMEUR, Rarete.LEGENDAIRE, "Première graine", "Tous les champs de FarmLand viennent d'elle."),

    VIEILLE_BOTTE(JobType.PECHEUR, Rarete.COMMUNE, "Vieille botte", "Pointure 43. Il manque la gauche."),
    BOUTEILLE_MER(JobType.PECHEUR, Rarete.COMMUNE, "Bouteille à la mer", "« Vends tes jetons petit à petit. »"),
    PERLE_NOIRE(JobType.PECHEUR, Rarete.RARE, "Perle noire", "L'huître n'avait pas l'air d'accord."),
    BOUSSOLE(JobType.PECHEUR, Rarete.EPIQUE, "Boussole noyée", "Elle indique toujours le fond."),
    ECAILLE(JobType.PECHEUR, Rarete.LEGENDAIRE, "Écaille du Léviathan", "S'il en a perdu une, il en a d'autres."),

    CLOCHE(JobType.AGRICULTEUR, Rarete.COMMUNE, "Cloche rouillée", "Ding. Enfin, presque."),
    PLUME(JobType.AGRICULTEUR, Rarete.COMMUNE, "Plume arc-en-ciel", "Aucune poule n'avoue."),
    FER_DORE(JobType.AGRICULTEUR, Rarete.RARE, "Fer à cheval doré", "Accroche-le pointes vers le haut."),
    OEUF_MARBRE(JobType.AGRICULTEUR, Rarete.EPIQUE, "Œuf marbré", "Il est tiède. Il a bougé ?"),
    TOISON_OR(JobType.AGRICULTEUR, Rarete.LEGENDAIRE, "Toison d'or", "Des héros ont traversé des mers pour elle."),

    DENT_ZOMBIE(JobType.TUEUR, Rarete.COMMUNE, "Dent de zombie", "La petite souris n'en veut pas."),
    TOILE_ARGENT(JobType.TUEUR, Rarete.COMMUNE, "Toile argentée", "Plus solide qu'une corde."),
    OS_GRAVE(JobType.TUEUR, Rarete.RARE, "Os gravé", "Quelqu'un y comptait les jours."),
    OEIL_ANCIEN(JobType.TUEUR, Rarete.EPIQUE, "Œil ancien", "Il te suit quand tu bouges."),
    COURONNE(JobType.TUEUR, Rarete.LEGENDAIRE, "Couronne du roi squelette", "Le trône est libre, maintenant.");

    private final JobType metier;
    private final Rarete rarete;
    private final String nom;
    private final String texte;

    Trouvaille(JobType metier, Rarete rarete, String nom, String texte) {
        this.metier = metier;
        this.rarete = rarete;
        this.nom = nom;
        this.texte = texte;
    }

    public JobType getMetier() { return metier; }

    public Rarete getRarete() { return rarete; }

    public String getNom() { return nom; }

    public String getTexte() { return texte; }

    public String getModele() { return "trouvaille_" + name().toLowerCase(Locale.ROOT); }

    public String nomColore() { return rarete.getCouleur() + nom; }

    /** Les trouvailles d'un métier, de la plus commune à la plus rare. */
    public static List<Trouvaille> de(JobType metier) {
        List<Trouvaille> liste = new ArrayList<>();
        for (Trouvaille t : values()) if (t.metier == metier) liste.add(t);
        return liste;
    }
}
