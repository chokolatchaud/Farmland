package fr.kevyn.farmland.directives.gameplay.aventure.debut;

import fr.kevyn.farmland.directives.plot.interfaces.MenuPlotUpgrade;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EtapeDebutTest {

    private static final EtapeDebut.Situation RIEN = new EtapeDebut.Situation(false, false, 0, false, 0);

    @Test
    void recompensesTotales() {
        assertEquals(250, Arrays.stream(EtapeDebut.values()).mapToInt(EtapeDebut::getRecompense).sum());
        for (EtapeDebut e : EtapeDebut.values()) assertTrue(e.getRecompense() > 0);
    }

    @Test
    void lesEtapesFacilesRapportentPeu() {
        // sans travailler (plot + outil), un compte secondaire ne gagne presque rien
        assertTrue(EtapeDebut.PLOT.getRecompense() + EtapeDebut.OUTIL.getRecompense() <= 25);
    }

    @Test
    void lePremierAgrandissementEstPayableAvecLesRecompenses() {
        int avant = 0;
        for (EtapeDebut e : EtapeDebut.values()) if (e != EtapeDebut.AGRANDIR) avant += e.getRecompense();
        assertTrue(avant >= MenuPlotUpgrade.getCost(0), "un nouveau joueur ne doit jamais rester bloqué à la dernière étape");
    }

    @Test
    void numeroEnregistre() {
        assertNull(EtapeDebut.numero(null), "ancien joueur : pas de parcours");
        assertNull(EtapeDebut.numero(-1));
        assertNull(EtapeDebut.numero(5), "parcours fini");
        assertEquals(EtapeDebut.PLOT, EtapeDebut.numero(0));
        assertEquals(EtapeDebut.AGRANDIR, EtapeDebut.numero(4));
    }

    @Test
    void rienFaitAucuneEtapeReussie() {
        for (EtapeDebut e : EtapeDebut.values()) assertFalse(e.reussie(RIEN), e.name());
    }

    @Test
    void chaqueEtapeASaCondition() {
        assertTrue(EtapeDebut.PLOT.reussie(new EtapeDebut.Situation(true, false, 0, false, 0)));
        assertTrue(EtapeDebut.OUTIL.reussie(new EtapeDebut.Situation(false, true, 0, false, 0)));
        assertFalse(EtapeDebut.JETONS.reussie(new EtapeDebut.Situation(true, true, 9, true, 1)));
        assertTrue(EtapeDebut.JETONS.reussie(new EtapeDebut.Situation(false, false, 10, false, 0)));
        assertTrue(EtapeDebut.VENDRE.reussie(new EtapeDebut.Situation(false, false, 0, true, 0)));
        assertTrue(EtapeDebut.AGRANDIR.reussie(new EtapeDebut.Situation(false, false, 0, false, 1)));
    }
}
