package agh.po.symulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkrzyniaBiegowTest {

    @Test
    void testZmianyBiegow() throws Exception {
        Sprzeglo sprzeglo = new Sprzeglo("Sprzęgło", 500, 10);

        SkrzyniaBiegow skrzynia = new SkrzyniaBiegow(
                "Skrzynia", 2000, 50, "Manualna", 6, sprzeglo);

        skrzynia.wcisnijSprzeglo();
        skrzynia.zmienBieg(2);
        assertEquals(2, skrzynia.getAktualnyBieg());

        skrzynia.zmienBieg(7);
        assertEquals(2, skrzynia.getAktualnyBieg());

        skrzynia.puscSprzeglo();
        assertThrows(Exception.class, () -> skrzynia.zmienBieg(3));
    }
}