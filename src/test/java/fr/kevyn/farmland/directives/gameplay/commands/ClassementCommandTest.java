package fr.kevyn.farmland.directives.gameplay.commands;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassementCommandTest {

    @Test
    void premiersParNiveauPuisXp() {
        List<ClassementCommand.Entree> entrees = List.of(
                new ClassementCommand.Entree("A", 5, 10),
                new ClassementCommand.Entree("B", 9, 0),
                new ClassementCommand.Entree("C", 5, 80),
                new ClassementCommand.Entree("D", 1, 0));
        List<ClassementCommand.Entree> top = ClassementCommand.premiers(entrees, 3);
        assertEquals(List.of("B", "C", "A"), top.stream().map(ClassementCommand.Entree::nom).toList());
    }

    @Test
    void moinsDeJoueursQueDePlaces() {
        assertTrue(ClassementCommand.premiers(List.of(), 3).isEmpty());
        assertEquals(1, ClassementCommand.premiers(List.of(new ClassementCommand.Entree("A", 1, 1)), 10).size());
    }

    @Test
    void cinqMetiers() {
        assertEquals(5, ClassementCommand.METIERS.size());
    }
}
