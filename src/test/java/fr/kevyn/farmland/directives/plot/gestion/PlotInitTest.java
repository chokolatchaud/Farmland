package fr.kevyn.farmland.directives.plot.gestion;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PlotInitTest {

    @Test
    void mondeDePlotDonneLUuidDuJoueur() {
        UUID uuid = UUID.randomUUID();
        assertEquals(uuid, PlotInit.uuidDuMonde(uuid.toString()));
    }

    @Test
    void autresMondesIgnores() {
        assertNull(PlotInit.uuidDuMonde("world"));
        assertNull(PlotInit.uuidDuMonde("ChokoLatChaud2"));
        assertNull(PlotInit.uuidDuMonde(""));
        assertNull(PlotInit.uuidDuMonde(null));
    }
}
