package fr.kevyn.farmland.directives.plot.interfaces;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Prix des agrandissements de plot (/plot buy). */
class MenuPlotUpgradeTest {

    @Test
    void lesSeptPremiersRestentACinquante() {
        for (int r = 0; r < 7; r++) assertEquals(50, MenuPlotUpgrade.getCost(r), "rang " + r);
    }

    @Test
    void prixSelonLeTerrainGagneDesLeHuitieme() {
        assertEquals(437, MenuPlotUpgrade.getCost(7));    // 85 -> 90 : 875 blocs
        assertEquals(762, MenuPlotUpgrade.getCost(20));   // 150 -> 155 : 1 525 blocs
        assertEquals(787, MenuPlotUpgrade.getCost(21));   // palier 2 : pas de saut
        assertEquals(2862, MenuPlotUpgrade.getCost(104));
        assertEquals(5487, MenuPlotUpgrade.getCost(209));
    }

    @Test
    void chaqueRangCouteVingtCinqDePlus() {
        for (int r = 8; r < 1000; r++) {
            assertEquals(25, MenuPlotUpgrade.getCost(r) - MenuPlotUpgrade.getCost(r - 1), "rang " + r);
        }
    }

    @Test
    void prixEgalALaMoitieDeLaSurfaceGagnee() {
        for (int r = 7; r < 1000; r++) {
            int avant = 50 + 5 * r;
            int apres = avant + 5;
            assertEquals((apres * apres - avant * avant) / 2, MenuPlotUpgrade.getCost(r), "rang " + r);
        }
    }

    @Test
    void rangNegatifRefuse() {
        assertEquals(-1, MenuPlotUpgrade.getCost(-1));
    }

    @Test
    void coutsTotaux() {
        assertEquals(350, total(7));        // 85 x 85
        assertEquals(8_743, total(21));     // 155 x 155
        assertEquals(63_322, total(63));    // 365 x 365
        assertEquals(601_636, total(210));  // 1 100 x 1 100
    }

    private static int total(int rangs) {
        int total = 0;
        for (int r = 0; r < rangs; r++) total += MenuPlotUpgrade.getCost(r);
        return total;
    }
}
