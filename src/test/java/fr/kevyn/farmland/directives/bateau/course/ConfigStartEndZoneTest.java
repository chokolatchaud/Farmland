package fr.kevyn.farmland.directives.bateau.course;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigStartEndZoneTest {

    @Test
    void pluriel() {
        assertEquals("§eDépart dans 5 secondes", ConfigStartEndZone.messageDecompte(5));
        assertEquals("§eDépart dans 30 secondes", ConfigStartEndZone.messageDecompte(30));
    }

    @Test
    void singulier() {
        assertEquals("§eDépart dans 1 seconde", ConfigStartEndZone.messageDecompte(1));
    }

    @Test
    void rienAZero() {
        assertNull(ConfigStartEndZone.messageDecompte(0));
        assertNull(ConfigStartEndZone.messageDecompte(-1));
    }

    @Test
    void secondesAnnoncees() {
        StringBuilder annoncees = new StringBuilder();
        for (int s = 30; s >= 0; s--) {
            if (ConfigStartEndZone.messageDecompte(s) != null) annoncees.append(s).append(' ');
        }
        assertEquals("30 20 10 5 4 3 2 1 ", annoncees.toString());
    }

    @Test
    void messageDeDepartApresLeDecompte() {
        assertTrue(ConfigStartEndZone.MESSAGE_DEPART.contains("PARTEZ"));
    }

    @Test
    void dureeMaximaleDeLaCourse() {
        assertFalse(ConfigStartEndZone.estTempsEcoule(0));
        assertFalse(ConfigStartEndZone.estTempsEcoule(299));
        assertTrue(ConfigStartEndZone.estTempsEcoule(300));
        assertTrue(ConfigStartEndZone.estTempsEcoule(301), "jamais oubliée si un tick saute");
        assertTrue(ConfigStartEndZone.DUREE_MAX_SECONDES > 87, "plus long que le temps le plus lent connu");
    }

    @Test
    void alertesAvantLaFin() {
        StringBuilder alertes = new StringBuilder();
        for (int s = 0; s <= ConfigStartEndZone.DUREE_MAX_SECONDES; s++) {
            if (ConfigStartEndZone.messageTempsRestant(s) != null) alertes.append(s).append(' ');
        }
        assertEquals("240 290 ", alertes.toString());
    }

    @Test
    void avertissementArriveeUneSeuleFoisParEntree() {
        java.util.Set<java.util.UUID> avertis = new java.util.HashSet<>();
        java.util.UUID a = java.util.UUID.fromString("00000000-0000-0000-0000-00000000000a");
        java.util.UUID b = java.util.UUID.fromString("00000000-0000-0000-0000-00000000000b");
        assertTrue(ConfigStartEndZone.avertirUneFois(avertis, a, true), "entrée dans la zone : prévenu");
        for (int i = 0; i < 25; i++) {
            assertFalse(ConfigStartEndZone.avertirUneFois(avertis, a, true), "reste dans la zone : plus de message");
        }
        assertTrue(ConfigStartEndZone.avertirUneFois(avertis, b, true), "chaque joueur a son avertissement");
        assertFalse(ConfigStartEndZone.avertirUneFois(avertis, a, false), "sortie de la zone : rien");
        assertTrue(ConfigStartEndZone.avertirUneFois(avertis, a, true), "nouvelle entrée : prévenu à nouveau");
    }

    @Test
    void messageImmediatQuandOnRejoint() {
        assertTrue(ConfigStartEndZone.messageArrivee(30).contains("Départ dans 30 secondes"));
        assertTrue(ConfigStartEndZone.messageArrivee(1).contains("Départ dans 1 seconde."));
        assertTrue(ConfigStartEndZone.messageArrivee(12).contains("/joinboat pour quitter"));
    }
}
