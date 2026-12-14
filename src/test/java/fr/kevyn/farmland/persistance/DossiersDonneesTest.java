package fr.kevyn.farmland.persistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DossiersDonneesTest {

    @TempDir
    Path racine;

    private void creer(Path chemin, String contenu) throws IOException {
        Files.createDirectories(chemin.getParent());
        Files.writeString(chemin, contenu, StandardCharsets.UTF_8);
    }

    @Test
    void chaqueFichierASonDossier() {
        assertEquals(DossiersDonnees.BATEAU, DossiersDonnees.sousDossierDe("boat_times.json"));
        assertEquals(DossiersDonnees.HOLOGRAMMES, DossiersDonnees.sousDossierDe("holograms.json"));
        assertEquals(DossiersDonnees.MARCHE, DossiersDonnees.sousDossierDe("market_history.json"));
        assertEquals(DossiersDonnees.PLOTS, DossiersDonnees.sousDossierDe("plot_une.json"));
        assertEquals(DossiersDonnees.GAMEPLAY, DossiersDonnees.sousDossierDe("pendingvotes.yml"));
        assertEquals(DossiersDonnees.JOURNAL, DossiersDonnees.sousDossierDe("evenements.log"));
        assertEquals(DossiersDonnees.JOURNAL, DossiersDonnees.sousDossierDe("evenements-2026-11-10.log"));
    }

    @Test
    void reglagesEtAutresFichiersRestentALaRacine() {
        assertNull(DossiersDonnees.sousDossierDe("config.yml"));
        assertNull(DossiersDonnees.sousDossierDe("rewards.yml"));
        assertNull(DossiersDonnees.sousDossierDe("evenements-copie.log"));
        assertNull(DossiersDonnees.sousDossierDe("notes.txt"));
    }

    @Test
    void migrationDeplaceSansRienPerdre() throws IOException {
        creer(racine.resolve("market_history.json"), "{\"a\":1}");
        creer(racine.resolve("evenements-2026-11-10.log"), "ligne");
        creer(racine.resolve("config.yml"), "debug: false");

        List<String> lignes = DossiersDonnees.migrer(racine.toFile());

        assertEquals(2, lignes.size());
        assertFalse(Files.exists(racine.resolve("market_history.json")));
        assertEquals("{\"a\":1}", Files.readString(racine.resolve("marche/market_history.json")));
        assertEquals("ligne", Files.readString(racine.resolve("journal/evenements-2026-11-10.log")));
        assertTrue(Files.exists(racine.resolve("config.yml")));
    }

    @Test
    void fichierDejaRangeNEstPasEcrase() throws IOException {
        creer(racine.resolve("titres.json"), "ancien");
        creer(racine.resolve("gameplay/titres.json"), "nouveau");

        List<String> lignes = DossiersDonnees.migrer(racine.toFile());

        assertEquals(1, lignes.size());
        assertEquals("nouveau", Files.readString(racine.resolve("gameplay/titres.json")));
        assertEquals("ancien", Files.readString(racine.resolve("titres.json")));
    }

    @Test
    void secondeMigrationNeFaitRien() throws IOException {
        creer(racine.resolve("plot_jaime.json"), "{}");
        DossiersDonnees.migrer(racine.toFile());

        assertTrue(DossiersDonnees.migrer(racine.toFile()).isEmpty());
        assertTrue(new File(racine.toFile(), "plots/plot_jaime.json").isFile());
    }
}
