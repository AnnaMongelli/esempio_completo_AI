package biblioteca;

import java.util.Objects;

/**
 * Asserzioni minimali per i test, senza dipendere da un framework esterno.
 * Ogni asserzione fallita lancia un {@link AssertionError} con un messaggio
 * descrittivo, che {@link TestRunner} intercetta e riporta come FAIL.
 */
public final class Asserzioni {

    private Asserzioni() {
    }

    public static void assertEquals(Object atteso, Object attuale, String messaggio) {
        if (!Objects.equals(atteso, attuale)) {
            throw new AssertionError(messaggio + " - atteso: <" + atteso + "> ma era: <" + attuale + ">");
        }
    }

    public static void assertTrue(boolean condizione, String messaggio) {
        if (!condizione) {
            throw new AssertionError(messaggio);
        }
    }

    public static void assertFalse(boolean condizione, String messaggio) {
        assertTrue(!condizione, messaggio);
    }

    public static void assertNull(Object valore, String messaggio) {
        assertTrue(valore == null, messaggio + " - valore non nullo: " + valore);
    }
}
