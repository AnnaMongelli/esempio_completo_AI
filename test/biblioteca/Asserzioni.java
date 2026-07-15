package biblioteca;

/**
 * Asserzioni minimali per il TestRunner, senza dipendenze da framework esterni.
 * Ogni asserzione fallita lancia un AssertionError con un messaggio descrittivo.
 */
public final class Asserzioni {

    private Asserzioni() {
    }

    public static void assertUguale(Object atteso, Object attuale, String messaggio) {
        if (atteso == null ? attuale != null : !atteso.equals(attuale)) {
            throw new AssertionError(messaggio + " - atteso: <" + atteso + "> ma era: <" + attuale + ">");
        }
    }

    public static void assertVero(boolean condizione, String messaggio) {
        if (!condizione) {
            throw new AssertionError(messaggio);
        }
    }

    public static void assertFalso(boolean condizione, String messaggio) {
        if (condizione) {
            throw new AssertionError(messaggio);
        }
    }

    public static void assertNonNullo(Object valore, String messaggio) {
        if (valore == null) {
            throw new AssertionError(messaggio);
        }
    }

    public static void fallisci(String messaggio) {
        throw new AssertionError(messaggio);
    }
}
