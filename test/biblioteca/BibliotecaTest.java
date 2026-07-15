package biblioteca;

import java.util.List;

/** Test unitari per {@link Biblioteca}. */
public class BibliotecaTest {

    private Biblioteca nuovaBibliotecaVuota() {
        return new Biblioteca(new GestoreDati(TestSupport.percorsoFileTemporaneo("libri.db")));
    }

    public void testAggiungiLibroNuovoHaSuccesso() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();

        boolean aggiunto = biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));

        Asserzioni.assertTrue(aggiunto, "Un libro con isbn nuovo deve essere aggiunto");
        Asserzioni.assertEquals(1, biblioteca.elencaLibri().size(), "La lista deve contenere il libro aggiunto");
    }

    public void testAggiungiLibroConIsbnDuplicatoFallisce() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));

        boolean aggiunto = biblioteca.aggiungiLibro(new Libro("111", "Altro titolo", "Altro autore"));

        Asserzioni.assertFalse(aggiunto, "Un isbn duplicato non deve essere aggiunto");
        Asserzioni.assertEquals(1, biblioteca.elencaLibri().size(), "La lista non deve crescere con isbn duplicati");
    }

    public void testTrovaPerIsbnEIndifferenteAMaiuscoleMinuscole() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("ABC-111", "Titolo", "Autore"));

        Asserzioni.assertTrue(biblioteca.trovaPerIsbn("abc-111").isPresent(),
                "La ricerca per isbn deve ignorare maiuscole/minuscole");
    }

    public void testCercaPerTitoloTrovaCorrispondenzeParziali() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Il nome della rosa", "Umberto Eco"));
        biblioteca.aggiungiLibro(new Libro("222", "Effective Java", "Joshua Bloch"));

        List<Libro> risultati = biblioteca.cercaPerTitolo("nome della");

        Asserzioni.assertEquals(1, risultati.size(), "Deve trovare solo il libro con titolo corrispondente");
        Asserzioni.assertEquals("111", risultati.get(0).getIsbn(), "Deve trovare il libro corretto");
    }

    public void testCercaPerAutoreTrovaCorrispondenzeParziali() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Il nome della rosa", "Umberto Eco"));
        biblioteca.aggiungiLibro(new Libro("222", "Effective Java", "Joshua Bloch"));

        List<Libro> risultati = biblioteca.cercaPerAutore("bloch");

        Asserzioni.assertEquals(1, risultati.size(), "Deve trovare solo il libro con autore corrispondente");
        Asserzioni.assertEquals("222", risultati.get(0).getIsbn(), "Deve trovare il libro corretto");
    }

    public void testPrestaLibroDisponibileLoRendeIndisponibile() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));

        String messaggio = biblioteca.prestaLibro("111", "Mario Rossi");

        Asserzioni.assertTrue(messaggio.contains("Mario Rossi"), "Il messaggio deve indicare il prestatario");
        Asserzioni.assertTrue(biblioteca.elencaDisponibili().isEmpty(),
                "Il libro prestato non deve essere tra i disponibili");
    }

    public void testPrestaLibroGiaInPrestitoNonSovrascriveIlPrestatario() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));
        biblioteca.prestaLibro("111", "Mario Rossi");

        biblioteca.prestaLibro("111", "Luigi Verdi");

        Asserzioni.assertEquals("Mario Rossi", biblioteca.trovaPerIsbn("111").get().getPrestatoA(),
                "Il secondo prestito non deve sovrascrivere il prestatario originale");
    }

    public void testPrestaLibroConIsbnInesistenteRestituisceMessaggioDiErrore() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();

        String messaggio = biblioteca.prestaLibro("non-esiste", "Mario Rossi");

        Asserzioni.assertTrue(messaggio.toLowerCase().contains("nessun libro"),
                "Deve segnalare che il libro non esiste");
    }

    public void testRestituisciLibroLoRendeDiNuovoDisponibile() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));
        biblioteca.prestaLibro("111", "Mario Rossi");

        biblioteca.restituisciLibro("111");

        Asserzioni.assertEquals(1, biblioteca.elencaDisponibili().size(),
                "Dopo la restituzione il libro deve essere disponibile");
    }

    public void testRestituisciLibroNonInPrestitoRestituisceMessaggioDiErrore() {
        Biblioteca biblioteca = nuovaBibliotecaVuota();
        biblioteca.aggiungiLibro(new Libro("111", "Titolo", "Autore"));

        String messaggio = biblioteca.restituisciLibro("111");

        Asserzioni.assertTrue(messaggio.toLowerCase().contains("non risulta in prestito"),
                "Deve segnalare che il libro non era in prestito");
    }
}
