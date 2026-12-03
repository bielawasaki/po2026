package agh.po.symulator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SilnikTest {

    @Test
    void testObrotow() {
        Silnik silnik = new Silnik("V8", 5000, 200,
                400, 8, 4.0f, 7000);

        silnik.uruchom();
        assertEquals(500, silnik.getObroty());

        silnik.zwiekszObroty();
        assertEquals(600, silnik.getObroty());

        silnik.zatrzymaj();
        assertEquals(0, silnik.getObroty());
    }
}