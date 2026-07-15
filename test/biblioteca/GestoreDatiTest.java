package biblioteca;

import java.time.LocalDate;
import java.util.List;

/** Test unitari per {@link GestoreDati}. */
public class GestoreDatiTest {

    public void testCaricaLibriDaFileInesistenteRestituisceListaVuota() {
        GestoreDati gestoreDati = new GestoreDati(TestSupport.percorsoFileTemporaneo("libri.db"));

        List<Libro> libri = gestoreDati.caricaLibri();

        Asserzioni.assertTrue(libri.isEmpty(), "Un file inesistente deve produrre una lista vuota");
    }

    public void testSalvaECaricaLibroDisponibile() {
        GestoreDati gestoreDati = new GestoreDati(TestSupport.percorsoFileTemporaneo("libri.db"));
        Libro originale = new Libro("978-1", "Titolo", "Autore");

        gestoreDati.salvaLibri(List.of(originale));
        List<Libro> ricaricati = gestoreDati.caricaLibri();

        Asserzioni.assertEquals(1, ricaricati.size(), "Deve essere ricaricato un solo libro");
        Libro ricaricato = ricaricati.get(0);
        Asserzioni.assertEquals(originale.getIsbn(), ricaricato.getIsbn(), "L'isbn deve corrispondere");
        Asserzioni.assertEquals(originale.getTitolo(), ricaricato.getTitolo(), "Il titolo deve corrispondere");
        Asserzioni.assertEquals(originale.getAutore(), ricaricato.getAutore(), "L'autore deve corrispondere");
        Asserzioni.assertTrue(ricaricato.isDisponibile(), "Il libro ricaricato deve essere disponibile");
    }

    public void testSalvaECaricaLibroInPrestitoManteneIDatiDelPrestito() {
        GestoreDati gestoreDati = new GestoreDati(TestSupport.percorsoFileTemporaneo("libri.db"));
        Libro originale = new Libro("978-2", "Titolo", "Autore");
        originale.presta("Mario Rossi");

        gestoreDati.salvaLibri(List.of(originale));
        Libro ricaricato = gestoreDati.caricaLibri().get(0);

        Asserzioni.assertFalse(ricaricato.isDisponibile(), "Il libro ricaricato deve risultare in prestito");
        Asserzioni.assertEquals("Mario Rossi", ricaricato.getPrestatoA(), "Il prestatario deve essere ricaricato");
        Asserzioni.assertEquals(LocalDate.now(), ricaricato.getDataPrestito(), "La data di prestito deve essere ricaricata");
    }
}
