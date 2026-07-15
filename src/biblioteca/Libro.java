package biblioteca;

import java.time.LocalDate;

/**
 * Rappresenta un libro della biblioteca. L'ISBN è usato come chiave univoca.
 */
public class Libro {

    private final String isbn;
    private String titolo;
    private String autore;
    private boolean disponibile;
    private String prestatoA;
    private LocalDate dataPrestito;

    /**
     * Crea un nuovo libro disponibile (nessun prestito in corso).
     *
     * @param isbn    codice ISBN, usato come chiave univoca del libro
     * @param titolo  titolo del libro
     * @param autore  autore del libro
     */
    public Libro(String isbn, String titolo, String autore) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.autore = autore;
        this.disponibile = true;
        this.prestatoA = null;
        this.dataPrestito = null;
    }

    /**
     * Crea un libro con uno stato di prestito esplicito, usato da
     * {@link GestoreDati} per ricostruire i libri letti dal file dati.
     *
     * @param isbn          codice ISBN, usato come chiave univoca del libro
     * @param titolo        titolo del libro
     * @param autore        autore del libro
     * @param disponibile   {@code true} se il libro non è attualmente in prestito
     * @param prestatoA     nome di chi ha il libro in prestito, o {@code null} se disponibile
     * @param dataPrestito  data in cui è iniziato il prestito, o {@code null} se disponibile
     */
    public Libro(String isbn, String titolo, String autore, boolean disponibile,
                 String prestatoA, LocalDate dataPrestito) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.autore = autore;
        this.disponibile = disponibile;
        this.prestatoA = prestatoA;
        this.dataPrestito = dataPrestito;
    }

    /** @return il codice ISBN, chiave univoca del libro */
    public String getIsbn() {
        return isbn;
    }

    /** @return il titolo del libro */
    public String getTitolo() {
        return titolo;
    }

    /** @return l'autore del libro */
    public String getAutore() {
        return autore;
    }

    /** @return {@code true} se il libro non è attualmente in prestito */
    public boolean isDisponibile() {
        return disponibile;
    }

    /** @return il nome di chi ha il libro in prestito, o {@code null} se disponibile */
    public String getPrestatoA() {
        return prestatoA;
    }

    /** @return la data di inizio del prestito in corso, o {@code null} se disponibile */
    public LocalDate getDataPrestito() {
        return dataPrestito;
    }

    /**
     * Segna il libro come prestato a partire da oggi.
     *
     * @param nomePrestatario nome della persona a cui viene prestato il libro
     */
    public void presta(String nomePrestatario) {
        this.disponibile = false;
        this.prestatoA = nomePrestatario;
        this.dataPrestito = LocalDate.now();
    }

    /** Segna il libro come restituito, azzerando i dati del prestito. */
    public void restituisci() {
        this.disponibile = true;
        this.prestatoA = null;
        this.dataPrestito = null;
    }

    @Override
    public String toString() {
        String stato = disponibile
                ? "disponibile"
                : "in prestito a " + prestatoA + " dal " + dataPrestito;
        return "ISBN: %s | %s | %s | %s".formatted(isbn, titolo, autore, stato);
    }
}
