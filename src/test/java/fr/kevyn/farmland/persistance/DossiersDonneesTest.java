package fr.kevyn.farmland.persistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DossiersDonneesTest {

    @TempDir
    Path racine;

    @Test
    void sousDossierCreeSiAbsent() {
        File dossier = DossiersDonnees.dossier(racine.toFile(), DossiersDonnees.MARCHE);

        assertTrue(dossier.isDirectory());
        assertEquals(racine.resolve("marche").toFile(), dossier);
    }

    @Test
    void sousDossierExistantGarde() {
        File premier = DossiersDonnees.dossier(racine.toFile(), DossiersDonnees.JOURNAL);
        File second = DossiersDonnees.dossier(racine.toFile(), DossiersDonnees.JOURNAL);

        assertEquals(premier, second);
        assertTrue(second.isDirectory());
    }
}
