package biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Logica di gestione dei libri: inserimento, ricerca, prestito e restituzione.
 * Ogni operazione che modifica lo stato viene persistita tramite GestoreDati.
 */
public class Biblioteca {

    private final List<Libro> libri;
    private final GestoreDati gestoreDati;

    public Biblioteca(GestoreDati gestoreDati) {
        this.gestoreDati = gestoreDati;
        this.libri = gestoreDati.caricaLibri();
    }

    public boolean aggiungiLibro(Libro libro) {
        boolean isbnGiaPresente = trovaPerIsbn(libro.getIsbn()).isPresent();
        if (isbnGiaPresente) {
            return false;
        }
        libri.add(libro);
        gestoreDati.salvaLibri(libri);
        return true;
    }

    public List<Libro> elencaLibri() {
        return new ArrayList<>(libri);
    }

    public List<Libro> elencaDisponibili() {
        return libri.stream().filter(Libro::isDisponibile).toList();
    }

    public Optional<Libro> trovaPerIsbn(String isbn) {
        return libri.stream().filter(l -> l.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    public List<Libro> cercaPerTitolo(String titolo) {
        String chiave = titolo.toLowerCase();
        return libri.stream().filter(l -> l.getTitolo().toLowerCase().contains(chiave)).toList();
    }

    public List<Libro> cercaPerAutore(String autore) {
        String chiave = autore.toLowerCase();
        return libri.stream().filter(l -> l.getAutore().toLowerCase().contains(chiave)).toList();
    }

    public String prestaLibro(String isbn, String nomePrestatario) {
        Optional<Libro> libroOpt = trovaPerIsbn(isbn);
        if (libroOpt.isEmpty()) {
            return "Nessun libro trovato con ISBN " + isbn;
        }
        Libro libro = libroOpt.get();
        if (!libro.isDisponibile()) {
            return "Il libro \"" + libro.getTitolo() + "\" e' gia' in prestito a " + libro.getPrestatoA();
        }
        libro.presta(nomePrestatario);
        gestoreDati.salvaLibri(libri);
        return "Libro \"" + libro.getTitolo() + "\" prestato a " + nomePrestatario;
    }

    public String restituisciLibro(String isbn) {
        Optional<Libro> libroOpt = trovaPerIsbn(isbn);
        if (libroOpt.isEmpty()) {
            return "Nessun libro trovato con ISBN " + isbn;
        }
        Libro libro = libroOpt.get();
        if (libro.isDisponibile()) {
            return "Il libro \"" + libro.getTitolo() + "\" non risulta in prestito";
        }
        libro.restituisci();
        gestoreDati.salvaLibri(libri);
        return "Libro \"" + libro.getTitolo() + "\" restituito correttamente";
    }
}
