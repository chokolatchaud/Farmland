package fr.kevyn.farmland.directives.gameplay.aventure.cadeau;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CadeauCalcTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 20);

    @Test
    void unSeulCadeauParJour() {
        assertTrue(CadeauCalc.disponible(null, JOUR));
        assertTrue(CadeauCalc.disponible("2026-12-19", JOUR));
        assertFalse(CadeauCalc.disponible("2026-12-20", JOUR));
        assertFalse(CadeauCalc.disponible("2026-12-21", JOUR)); // horloge reculée : pas de second cadeau
    }

    @Test
    void serieDeSeptJours() {
        String dernier = null;
        int serie = 0;
        LocalDate jour = JOUR;
        for (int attendu : new int[] {1, 2, 3, 4, 5, 6, 7, 1, 2}) {
            serie = CadeauCalc.jourSuivant(dernier, serie, jour);
            assertEquals(attendu, serie);
            dernier = jour.toString();
            jour = jour.plusDays(1);
        }
    }

    @Test
    void jourManqueOuDateIllisible() {
        assertEquals(1, CadeauCalc.jourSuivant("2026-12-18", 5, JOUR));
        assertEquals(1, CadeauCalc.jourSuivant("n'importe quoi", 5, JOUR));
        assertEquals(1, CadeauCalc.jourSuivant("2026-12-19", -3, JOUR));
    }

    @Test
    void totalDeLaSemaine() {
        int total = 0;
        for (int m : CadeauCalc.MONTANTS) total += m;
        assertEquals(2_400, total);
    }
}
