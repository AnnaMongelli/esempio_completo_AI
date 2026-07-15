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

    /**
     * Crea il servizio caricando in memoria i libri già presenti nel database.
     *
     * @param gestoreDati componente di persistenza usato per leggere e salvare i libri
     */
    public Biblioteca(GestoreDati gestoreDati) {
        this.gestoreDati = gestoreDati;
        this.libri = gestoreDati.caricaLibri();
    }

    /**
     * Aggiunge un nuovo libro, se il suo ISBN non è già presente.
     *
     * @param libro libro da aggiungere
     * @return {@code true} se il libro è stato aggiunto, {@code false} se l'ISBN era già in uso
     */
    public boolean aggiungiLibro(Libro libro) {
        boolean isbnGiaPresente = trovaPerIsbn(libro.getIsbn()).isPresent();
        if (isbnGiaPresente) {
            return false;
        }
        libri.add(libro);
        gestoreDati.salvaLibri(libri);
        return true;
    }

    /** @return una copia della lista di tutti i libri della biblioteca */
    public List<Libro> elencaLibri() {
        return new ArrayList<>(libri);
    }

    /** @return i libri attualmente non in prestito */
    public List<Libro> elencaDisponibili() {
        return libri.stream().filter(Libro::isDisponibile).toList();
    }

    /**
     * Cerca un libro per ISBN esatto (case-insensitive).
     *
     * @param isbn ISBN da cercare
     * @return il libro corrispondente, se presente
     */
    public Optional<Libro> trovaPerIsbn(String isbn) {
        return libri.stream().filter(l -> l.getIsbn().equalsIgnoreCase(isbn)).findFirst();
    }

    /**
     * Cerca i libri il cui titolo contiene il testo indicato (case-insensitive).
     *
     * @param titolo testo da cercare nel titolo
     * @return i libri corrispondenti, eventualmente vuota
     */
    public List<Libro> cercaPerTitolo(String titolo) {
        String chiave = titolo.toLowerCase();
        return libri.stream().filter(l -> l.getTitolo().toLowerCase().contains(chiave)).toList();
    }

    /**
     * Cerca i libri il cui autore contiene il testo indicato (case-insensitive).
     *
     * @param autore testo da cercare nell'autore
     * @return i libri corrispondenti, eventualmente vuota
     */
    public List<Libro> cercaPerAutore(String autore) {
        String chiave = autore.toLowerCase();
        return libri.stream().filter(l -> l.getAutore().toLowerCase().contains(chiave)).toList();
    }

    /**
     * Presta un libro disponibile a una persona.
     *
     * @param isbn            ISBN del libro da prestare
     * @param nomePrestatario nome della persona a cui viene prestato il libro
     * @return un messaggio descrittivo dell'esito dell'operazione
     */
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

    /**
     * Restituisce un libro attualmente in prestito.
     *
     * @param isbn ISBN del libro da restituire
     * @return un messaggio descrittivo dell'esito dell'operazione
     */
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
