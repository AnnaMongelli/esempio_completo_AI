package biblioteca;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * "Database" a file di testo: un libro per riga, campi separati da ';'.
 * Formato riga: isbn;titolo;autore;disponibile;prestatoA;dataPrestito
 * I campi assenti (nessun prestito) sono rappresentati da "-".
 */
public class GestoreDati {

    private static final String SEPARATORE = ";";
    private final Path file;

    /**
     * @param file percorso del file di testo usato come database dei libri
     */
    public GestoreDati(Path file) {
        this.file = file;
    }

    /**
     * Carica tutti i libri dal file dati.
     *
     * @return la lista dei libri letti, vuota se il file non esiste ancora
     * @throws UncheckedIOException se la lettura del file fallisce
     */
    public List<Libro> caricaLibri() {
        try {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<Libro> libri = new ArrayList<>();
            for (String riga : righe) {
                if (riga.isBlank()) {
                    continue;
                }
                libri.add(parseRiga(riga));
            }
            return libri;
        } catch (IOException e) {
            throw new UncheckedIOException("Errore nella lettura del database libri: " + file, e);
        }
    }

    /**
     * Sovrascrive il file dati con l'intera lista di libri passata.
     *
     * @param libri lista completa dei libri da persistere
     * @throws UncheckedIOException se la scrittura del file fallisce
     */
    public void salvaLibri(List<Libro> libri) {
        try {
            List<String> righe = libri.stream()
                    .map(this::formattaRiga)
                    .collect(Collectors.toList());
            Files.write(file, righe, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Errore nella scrittura del database libri: " + file, e);
        }
    }

    private String formattaRiga(Libro libro) {
        String prestatoA = libro.getPrestatoA() == null ? "-" : libro.getPrestatoA();
        String dataPrestito = libro.getDataPrestito() == null ? "-" : libro.getDataPrestito().toString();
        return String.join(SEPARATORE,
                libro.getIsbn(),
                libro.getTitolo(),
                libro.getAutore(),
                String.valueOf(libro.isDisponibile()),
                prestatoA,
                dataPrestito);
    }

    private Libro parseRiga(String riga) {
        String[] campi = riga.split(SEPARATORE, -1);
        String isbn = campi[0];
        String titolo = campi[1];
        String autore = campi[2];
        boolean disponibile = Boolean.parseBoolean(campi[3]);
        String prestatoA = "-".equals(campi[4]) ? null : campi[4];
        LocalDate dataPrestito = "-".equals(campi[5]) ? null : LocalDate.parse(campi[5]);
        return new Libro(isbn, titolo, autore, disponibile, prestatoA, dataPrestito);
    }
}
