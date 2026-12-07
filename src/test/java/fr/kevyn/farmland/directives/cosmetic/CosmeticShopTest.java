package fr.kevyn.farmland.directives.cosmetic;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CosmeticShopTest {

    @Test
    void laCaseAVenirNeSAchetePas() {
        CosmeticShop.Cosmetic aVenir = CosmeticShop.getById(9);
        assertNotNull(aVenir);
        assertTrue(aVenir.estAVenir(), "« A venir » : jamais achetable");
        assertTrue(new CosmeticShop.Cosmetic(99, "test", CosmeticShop.PRIX_A_VENIR, "custom:nul").estAVenir());
        assertFalse(new CosmeticShop.Cosmetic(99, "test", CosmeticShop.PRIX_A_VENIR - 1, "custom:x").estAVenir());
    }

    @Test
    void lesVraisChapeauxRestentEnVente() {
        Set<Integer> ids = new HashSet<>();
        int enVente = 0;
        for (CosmeticShop.Cosmetic c : CosmeticShop.COSMETICS) {
            assertTrue(ids.add(c.id), "id en double : " + c.id);
            assertTrue(c.price > 0, c.name);
            if (!c.estAVenir()) enVente++;
        }
        assertTrue(enVente >= 9, "les 9 chapeaux existants restent achetables");
        assertTrue(CosmeticShop.COSMETICS.size() <= 18, "le menu n'a que 18 cases");
    }
}
