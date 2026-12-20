package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

/** Rareté d'une trouvaille : poids du tirage et prime en $FB quand on l'a déjà. */
public enum Rarete {

    COMMUNE("Commune", "§a", 700, 25),
    RARE("Rare", "§9", 220, 75),
    EPIQUE("Épique", "§5", 70, 250),
    LEGENDAIRE("Légendaire", "§6", 10, 1_500);

    private final String nom;
    private final String couleur;
    private final int poids;
    private final int prime;

    Rarete(String nom, String couleur, int poids, int prime) {
        this.nom = nom;
        this.couleur = couleur;
        this.poids = poids;
        this.prime = prime;
    }

    public String getNom() { return nom; }

    public String getCouleur() { return couleur; }

    public int getPoids() { return poids; }

    public int getPrime() { return prime; }
}
