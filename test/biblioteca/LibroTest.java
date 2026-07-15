package biblioteca;

import java.time.LocalDate;

/** Test unitari per {@link Libro}. */
public class LibroTest {

    public void testCostruttoreSemplificatoCreaLibroDisponibile() {
        Libro libro = new Libro("123", "Titolo", "Autore");

        Asserzioni.assertTrue(libro.isDisponibile(), "Un libro nuovo deve essere disponibile");
        Asserzioni.assertNull(libro.getPrestatoA(), "Un libro nuovo non deve avere un prestatario");
        Asserzioni.assertNull(libro.getDataPrestito(), "Un libro nuovo non deve avere una data di prestito");
    }

    public void testPrestaSegnaIlLibroNonDisponibile() {
        Libro libro = new Libro("123", "Titolo", "Autore");

        libro.presta("Mario Rossi");

        Asserzioni.assertFalse(libro.isDisponibile(), "Dopo il prestito il libro non deve essere disponibile");
        Asserzioni.assertEquals("Mario Rossi", libro.getPrestatoA(), "Il prestatario deve essere memorizzato");
        Asserzioni.assertEquals(LocalDate.now(), libro.getDataPrestito(), "La data di prestito deve essere oggi");
    }

    public void testRestituisciAzzeraIDatiDiPrestito() {
        Libro libro = new Libro("123", "Titolo", "Autore");
        libro.presta("Mario Rossi");

        libro.restituisci();

        Asserzioni.assertTrue(libro.isDisponibile(), "Dopo la restituzione il libro deve essere disponibile");
        Asserzioni.assertNull(libro.getPrestatoA(), "Dopo la restituzione non deve avere un prestatario");
        Asserzioni.assertNull(libro.getDataPrestito(), "Dopo la restituzione non deve avere una data di prestito");
    }

    public void testToStringContieneICampiPrincipali() {
        Libro libro = new Libro("123", "Il nome della rosa", "Umberto Eco");

        String testo = libro.toString();

        Asserzioni.assertTrue(testo.contains("123"), "toString deve contenere l'isbn");
        Asserzioni.assertTrue(testo.contains("Il nome della rosa"), "toString deve contenere il titolo");
        Asserzioni.assertTrue(testo.contains("Umberto Eco"), "toString deve contenere l'autore");
    }
}
