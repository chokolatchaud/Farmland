package fr.kevyn.farmland.directives.gameplay.aventure.debut;

/**
 * Les 5 étapes du début de partie, dans l'ordre. Le numéro enregistré dans aventure.json est
 * la position dans cette liste : ne pas changer l'ordre.
 */
public enum EtapeDebut {

    PLOT("Va sur ton plot", "C'est ton monde à toi : tu y construis ce que tu veux.", "/plot home", 10),
    OUTIL("Prends un outil de métier", "La canne à pêche est la plus rapide pour débuter.", "/peche", 15),
    JETONS("Gagne 10 jetons", "Creuse un trou d'un bloc, verse ton seau d'eau dedans, puis pêche.", null, 50),
    VENDRE("Vends tes jetons", "Clique sur tes jetons dans ton sac, puis choisis combien vendre.", "/bag", 75),
    AGRANDIR("Agrandis ton plot", "Clique sur la case du prochain achat : ton plot gagne 5 blocs de large.", "/plot buy", 100);

    /** Jetons à gagner pendant l'étape JETONS (tous métiers confondus). */
    public static final int JETONS_A_GAGNER = 10;

    private final String titre;
    private final String aide;
    private final String commande;
    private final int recompense;

    EtapeDebut(String titre, String aide, String commande, int recompense) {
        this.titre = titre;
        this.aide = aide;
        this.commande = commande;
        this.recompense = recompense;
    }

    public String getTitre() { return titre; }

    public String getAide() { return aide; }

    /** Commande lancée en cliquant le message, ou null. */
    public String getCommande() { return commande; }

    /** Récompense en $FB, versée une seule fois. */
    public int getRecompense() { return recompense; }

    /** Étape enregistrée sous ce numéro, ou null si le parcours n'a pas commencé ou est fini. */
    static EtapeDebut numero(Integer numero) {
        return numero == null || numero < 0 || numero >= values().length ? null : values()[numero];
    }

    /** Vrai si l'étape est réussie dans cette situation. */
    boolean reussie(Situation s) {
        return switch (this) {
            case PLOT -> s.surSonPlot();
            case OUTIL -> s.aUnOutil();
            case JETONS -> s.jetonsGagnes() >= JETONS_A_GAGNER;
            case VENDRE -> s.aVendu();
            case AGRANDIR -> s.agrandissements() > 0;
        };
    }

    /** Ce que le joueur a fait depuis le début du parcours. */
    record Situation(boolean surSonPlot, boolean aUnOutil, int jetonsGagnes, boolean aVendu, int agrandissements) {
    }
}
