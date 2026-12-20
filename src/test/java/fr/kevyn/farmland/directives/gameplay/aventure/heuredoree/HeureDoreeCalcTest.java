package fr.kevyn.farmland.directives.gameplay.aventure.heuredoree;

import fr.kevyn.farmland.directives.infrastructure.JobType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeureDoreeCalcTest {

    @Test
    void doubleSansDeborder() {
        assertEquals(6, HeureDoreeCalc.doubler(3));
        assertEquals(Integer.MAX_VALUE, HeureDoreeCalc.doubler(Integer.MAX_VALUE));
    }

    @Test
    void attendUnJoueur() {
        assertFalse(HeureDoreeCalc.doitCommencer(1_000_000, 900_000, 0, 60_000));        // serveur vide
        assertFalse(HeureDoreeCalc.doitCommencer(1_000_000, 900_000, 970_000, 60_000));  // arrivé il y a 30 s
        assertFalse(HeureDoreeCalc.doitCommencer(1_000_000, 1_100_000, 100_000, 60_000)); // pas encore l'heure
        assertTrue(HeureDoreeCalc.doitCommencer(1_000_000, 900_000, 940_000, 60_000));
    }

    @Test
    void jamaisDeuxFoisLeMemeMetier() {
        for (JobType avant : JobType.values()) {
            for (int i = 0; i < 50; i++) assertNotEquals(avant, HeureDoreeCalc.tirer(avant, i));
        }
        assertEquals(JobType.MINEUR, HeureDoreeCalc.tirer(null, 0));
    }

    @Test
    void tempsRestant() {
        assertEquals("9:05", HeureDoreeCalc.temps(545_000));
        assertEquals("0:00", HeureDoreeCalc.temps(-5));
    }
}
