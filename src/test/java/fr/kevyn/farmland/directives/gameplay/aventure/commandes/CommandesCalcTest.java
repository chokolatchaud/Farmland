package fr.kevyn.farmland.directives.gameplay.aventure.commandes;

import fr.kevyn.farmland.directives.infrastructure.JobType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandesCalcTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 20);

    @Test
    void memeJoueurMemeJourMemesCommandes() {
        UUID id = UUID.nameUUIDFromBytes("test".getBytes());
        assertEquals(CommandesCalc.tirer(id, JOUR), CommandesCalc.tirer(id, JOUR));
    }

    @Test
    void troisMetiersEtTroisVillageoisDifferents() {
        Random r = new Random(1);
        for (int i = 0; i < 200; i++) {
            List<CommandesCalc.Commande> c = CommandesCalc.tirer(new UUID(r.nextLong(), r.nextLong()), JOUR);
            assertEquals(3, c.size());
            assertEquals(3, c.stream().map(CommandesCalc.Commande::metier).distinct().count());
            assertEquals(3, c.stream().map(CommandesCalc.Commande::villageois).distinct().count());
        }
    }

    @Test
    void quantitesEtPrix() {
        // Mineur à 15 $FB : 1000 / 15 = 66,7, arrondi à 70 jetons ; 70 x 15 x 1,2 = 1260
        int q = CommandesCalc.quantite(CommandesCalc.Taille.PETITE, JobType.MINEUR);
        assertEquals(70, q);
        assertEquals(1_260, CommandesCalc.prix(CommandesCalc.Taille.PETITE, JobType.MINEUR, q));
        // Farmeur à 8 $FB, grande commande : 750 jetons ; 750 x 8 x 1,4 = 8400
        assertEquals(750, CommandesCalc.quantite(CommandesCalc.Taille.GRANDE, JobType.FARMEUR));
        assertEquals(8_400, CommandesCalc.prix(CommandesCalc.Taille.GRANDE, JobType.FARMEUR, 750));
    }

    @Test
    void bonusTotalDuJourLimite() {
        // Ce que les commandes ajoutent par rapport au prix de base : moins de 3 700 $FB par jour
        for (JobType job : JobType.values()) {
            int bonus = 0;
            for (CommandesCalc.Taille t : CommandesCalc.Taille.values()) {
                int q = CommandesCalc.quantite(t, job);
                bonus += CommandesCalc.prix(t, job, q) - CommandesCalc.prix(t, job, q) * 100 / (100 + t.bonus);
            }
            assertTrue(bonus < 3_700, job + " : " + bonus);
        }
    }
}
