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

    public Libro(String isbn, String titolo, String autore) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.autore = autore;
        this.disponibile = true;
        this.prestatoA = null;
        this.dataPrestito = null;
    }

    public Libro(String isbn, String titolo, String autore, boolean disponibile,
                 String prestatoA, LocalDate dataPrestito) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.autore = autore;
        this.disponibile = disponibile;
        this.prestatoA = prestatoA;
        this.dataPrestito = dataPrestito;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getAutore() {
        return autore;
    }

    public boolean isDisponibile() {
        return disponibile;
    }

    public String getPrestatoA() {
        return prestatoA;
    }

    public LocalDate getDataPrestito() {
        return dataPrestito;
    }

    public void presta(String nomePrestatario) {
        this.disponibile = false;
        this.prestatoA = nomePrestatario;
        this.dataPrestito = LocalDate.now();
    }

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
