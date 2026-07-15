package biblioteca;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.nio.file.Files;

/**
 * Utilità comune ai test: fornisce percorsi di file temporanei non ancora
 * esistenti, per esercitare {@link GestoreDati} e {@link Autenticazione}
 * senza toccare i file dati reali dell'applicazione (in {@code data/}).
 */
final class TestSupport {

    private TestSupport() {
    }

    static Path percorsoFileTemporaneo(String nomeFile) {
        try {
            Path cartella = Files.createTempDirectory("biblioteca-test");
            cartella.toFile().deleteOnExit();
            return cartella.resolve(nomeFile);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
