package agh.po.symulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    @Test
    void przemiesc() {
        Position poz = new Position(90, 60);
        poz.przemiesc(1000, 5, new Position(5,-5));
        assertEquals(5, poz.x);
        assertEquals(-5, poz.y);

        Position poz2 = new Position(0, 0);
        poz2.przemiesc(1, 5, new Position(10, 0));
        assertEquals(5, poz2.x);
        assertEquals(0, poz2.y);

        Position poz3 = new Position(0, 0);
        poz3.przemiesc(1, 10, new Position(0, -20));
        assertEquals(0, poz3.x);
        assertEquals(-10, poz3.y);
    }
}