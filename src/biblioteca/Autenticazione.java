package biblioteca;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * Gestisce l'accesso del bibliotecario. Le credenziali sono salvate in un
 * file di testo (utente;hashPassword). Se il file non esiste viene creato
 * con un utente amministratore di default.
 */
public class Autenticazione {

    private static final String SEPARATORE = ";";
    private static final String UTENTE_DEFAULT = "admin";
    private static final String PASSWORD_DEFAULT = "admin123";

    private final Path file;

    /**
     * Crea il gestore delle credenziali. Se il file indicato non esiste
     * viene creato automaticamente con l'utente bibliotecario di default
     * (username {@code admin}, password {@code admin123}).
     *
     * @param file percorso del file di testo usato come database delle credenziali
     */
    public Autenticazione(Path file) {
        this.file = file;
        creaUtenteDefaultSeNecessario();
    }

    private void creaUtenteDefaultSeNecessario() {
        if (Files.exists(file)) {
            return;
        }
        try {
            String riga = UTENTE_DEFAULT + SEPARATORE + hash(PASSWORD_DEFAULT);
            Files.writeString(file, riga + System.lineSeparator(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Errore nella creazione dell'utente di default: " + file, e);
        }
    }

    /**
     * Verifica se username e password corrispondono a una credenziale salvata.
     * La password viene confrontata tramite il suo hash SHA-256, senza mai
     * essere salvata o letta in chiaro.
     *
     * @param username nome utente inserito
     * @param password password in chiaro inserita
     * @return {@code true} se le credenziali sono valide
     * @throws UncheckedIOException se la lettura del file fallisce
     */
    public boolean verificaCredenziali(String username, String password) {
        try {
            List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
            String hashInserito = hash(password);
            for (String riga : righe) {
                if (riga.isBlank()) {
                    continue;
                }
                String[] campi = riga.split(SEPARATORE, -1);
                if (campi[0].equals(username) && campi[1].equals(hashInserito)) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            throw new UncheckedIOException("Errore nella lettura delle credenziali: " + file, e);
        }
    }

    private String hash(String testo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(testo.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo di hashing non disponibile", e);
        }
    }
}
