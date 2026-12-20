package fr.kevyn.farmland.directives.gameplay.aventure.compagnons;

import fr.kevyn.farmland.directives.infrastructure.JobType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CompagnonTest {

    @Test
    void bonusDeTrouvaille() {
        assertEquals(0.20, Compagnon.TAUPE.bonus(JobType.MINEUR));
        assertEquals(0, Compagnon.TAUPE.bonus(JobType.PECHEUR));
        assertEquals(0.05, Compagnon.RENARD.bonus(JobType.TUEUR));
        assertEquals(0.20, Compagnon.DRAGONNET.bonus(JobType.TUEUR));
    }

    @Test
    void nomInconnuIgnore() {
        assertEquals(Compagnon.LOUTRE, Compagnon.depuisNom("LOUTRE"));
        assertNull(Compagnon.depuisNom("LICORNE"));
        assertNull(Compagnon.depuisNom(null));
    }
}
