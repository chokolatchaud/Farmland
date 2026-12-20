package fr.kevyn.farmland.directives.gameplay.aventure.carnet;

import fr.kevyn.farmland.directives.infrastructure.JobType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarnetCalcTest {

    @Test
    void cinqTrouvaillesParMetier() {
        for (JobType job : JobType.values()) {
            List<Rarete> raretes = Trouvaille.de(job).stream().map(Trouvaille::getRarete).toList();
            assertEquals(List.of(Rarete.COMMUNE, Rarete.COMMUNE, Rarete.RARE, Rarete.EPIQUE, Rarete.LEGENDAIRE), raretes);
        }
    }

    @Test
    void chanceParMetier() {
        assertEquals(1 / 120.0, CarnetCalc.chance(JobType.MINEUR, 1, 0), 1e-9);
        assertEquals(3 / 120.0, CarnetCalc.chance(JobType.FARMEUR, 3, 0), 1e-9); // récolte de 3 cultures
        assertEquals(7 / 120.0, CarnetCalc.chance(JobType.PECHEUR, 1, 0), 1e-9);
        assertEquals(1.2 / 120.0, CarnetCalc.chance(JobType.MINEUR, 1, 0.2), 1e-9);
        assertEquals(0, CarnetCalc.chance(JobType.MINEUR, 0, 0));
        assertEquals(0.5, CarnetCalc.chance(JobType.MINEUR, 10_000, 0));
    }

    @Test
    void repartitionDesRaretes() {
        Map<Rarete, Integer> n = new HashMap<>();
        for (int i = 0; i < 1000; i++) n.merge(CarnetCalc.tirer(JobType.TUEUR, Rarete.COMMUNE, i / 1000.0).getRarete(), 1, Integer::sum);
        assertEquals(700, n.get(Rarete.COMMUNE), 1);
        assertEquals(220, n.get(Rarete.RARE), 1);
        assertEquals(70, n.get(Rarete.EPIQUE), 1);
        assertEquals(10, n.get(Rarete.LEGENDAIRE), 1);
    }

    @Test
    void rareteMinimaleGarantie() {
        for (int i = 0; i < 1000; i++) {
            Trouvaille t = CarnetCalc.tirer(JobType.PECHEUR, Rarete.RARE, i / 1000.0);
            assertEquals(JobType.PECHEUR, t.getMetier());
            assertTrue(t.getRarete().compareTo(Rarete.RARE) >= 0);
        }
    }

    @Test
    void gainMoyenDesPrimesResteFaible() {
        // Une trouvaille déjà connue vaut en moyenne moins de 70 $FB (environ 900 $FB/h à 14 trouvailles/h)
        double moyenne = 0;
        for (Rarete r : Rarete.values()) moyenne += r.getPrime() * r.getPoids() / 1000.0;
        assertEquals(66.5, moyenne, 0.01);
    }

    @Test
    void pagePayeeUneSeuleFois() {
        Map<String, Integer> t = new HashMap<>();
        Set<String> payees = new HashSet<>();
        for (Trouvaille k : Trouvaille.de(JobType.MINEUR)) {
            assertFalse(CarnetCalc.encaisserPage(t, payees, JobType.MINEUR));
            t.put(k.name(), 1);
        }
        assertTrue(CarnetCalc.encaisserPage(t, payees, JobType.MINEUR));
        assertFalse(CarnetCalc.encaisserPage(t, payees, JobType.MINEUR));
        assertFalse(CarnetCalc.encaisserPage(t, payees, JobType.FARMEUR));
        assertEquals(5, CarnetCalc.decouvertes(t));
    }
}
