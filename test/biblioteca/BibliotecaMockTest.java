package biblioteca;

import java.time.LocalDate;
import java.util.List;

/**
 * Test di Biblioteca in isolamento: l'unica dipendenza esterna della classe è GestoreDati,
 * sostituita qui con GestoreDatiStub. A differenza di {@link BibliotecaTest} (che esercita
 * un vero GestoreDati su file temporanei), qui non viene mai toccato il filesystem e si
 * verificano anche le interazioni con la dipendenza (numero di salvataggi, stato salvato).
 */
public class BibliotecaMockTest {

    public void testAggiungiLibroNuovoRestituisceTrueESalva() {
        GestoreDatiStub stub = new GestoreDatiStub();
        Biblioteca biblioteca = new Biblioteca(stub);
        Libro nuovo = new Libro("111", "Il Nome della Rosa", "Umberto Eco");

        boolean aggiunto = biblioteca.aggiungiLibro(nuovo);

        Asserzioni.assertTrue(aggiunto, "aggiungiLibro deve restituire true per un ISBN nuovo");
        Asserzioni.assertEquals(1, biblioteca.elencaLibri().size(), "la lista deve contenere il libro aggiunto");
        Asserzioni.assertEquals(1, stub.getNumeroChiamateSalva(), "salvaLibri deve essere chiamato esattamente una volta");
        Asserzioni.assertTrue(stub.getUltimoSalvataggio().contains(nuovo), "il salvataggio deve includere il nuovo libro");
    }

    public void testAggiungiLibroIsbnDuplicatoRestituisceFalseNonSalva() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("111", "Titolo Esistente", "Autore Esistente")));
        Biblioteca biblioteca = new Biblioteca(stub);

        boolean aggiunto = biblioteca.aggiungiLibro(new Libro("111", "Altro Titolo", "Altro Autore"));

        Asserzioni.assertFalse(aggiunto, "aggiungiLibro deve restituire false per un ISBN duplicato");
        Asserzioni.assertEquals(1, biblioteca.elencaLibri().size(), "la lista non deve cambiare");
        Asserzioni.assertEquals(0, stub.getNumeroChiamateSalva(), "salvaLibri non deve essere chiamato se l'ISBN è duplicato");
    }

    public void testPrestaLibroDisponibileRestituisceMessaggioSuccesso() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("222", "Dune", "Frank Herbert")));
        Biblioteca biblioteca = new Biblioteca(stub);

        String esito = biblioteca.prestaLibro("222", "Mario Rossi");

        Asserzioni.assertEquals("Libro \"Dune\" prestato a Mario Rossi", esito, "messaggio di prestito riuscito inatteso");
        Libro libro = biblioteca.trovaPerIsbn("222").orElseThrow();
        Asserzioni.assertFalse(libro.isDisponibile(), "il libro deve risultare non disponibile dopo il prestito");
        Asserzioni.assertEquals("Mario Rossi", libro.getPrestatoA(), "il prestatario deve essere registrato sul libro");
        Asserzioni.assertEquals(1, stub.getNumeroChiamateSalva(), "il prestito deve persistere lo stato una volta");
    }

    public void testPrestaLibroGiaInPrestitoRestituisceMessaggioErroreNonSalvaDiNuovo() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("333", "1984", "George Orwell", false, "Luigi Bianchi", LocalDate.now())));
        Biblioteca biblioteca = new Biblioteca(stub);

        String esito = biblioteca.prestaLibro("333", "Mario Rossi");

        Asserzioni.assertEquals("Il libro \"1984\" e' gia' in prestito a Luigi Bianchi", esito, "messaggio di errore inatteso per libro già in prestito");
        Asserzioni.assertEquals(0, stub.getNumeroChiamateSalva(), "non si deve salvare nulla se il prestito viene rifiutato");
    }

    public void testPrestaLibroIsbnInesistenteRestituisceMessaggioErrore() {
        GestoreDatiStub stub = new GestoreDatiStub();
        Biblioteca biblioteca = new Biblioteca(stub);

        String esito = biblioteca.prestaLibro("999", "Mario Rossi");

        Asserzioni.assertEquals("Nessun libro trovato con ISBN 999", esito, "messaggio di errore inatteso per ISBN inesistente");
        Asserzioni.assertEquals(0, stub.getNumeroChiamateSalva(), "non si deve salvare nulla se l'ISBN non esiste");
    }

    public void testRestituisciLibroInPrestitoRestituisceMessaggioSuccesso() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("444", "Fahrenheit 451", "Ray Bradbury", false, "Anna Verdi", LocalDate.now())));
        Biblioteca biblioteca = new Biblioteca(stub);

        String esito = biblioteca.restituisciLibro("444");

        Asserzioni.assertEquals("Libro \"Fahrenheit 451\" restituito correttamente", esito, "messaggio di restituzione riuscita inatteso");
        Libro libro = biblioteca.trovaPerIsbn("444").orElseThrow();
        Asserzioni.assertTrue(libro.isDisponibile(), "il libro deve tornare disponibile dopo la restituzione");
        Asserzioni.assertEquals(1, stub.getNumeroChiamateSalva(), "la restituzione deve persistere lo stato una volta");
    }

    public void testRestituisciLibroNonInPrestitoRestituisceMessaggioErrore() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("555", "Moby Dick", "Herman Melville")));
        Biblioteca biblioteca = new Biblioteca(stub);

        String esito = biblioteca.restituisciLibro("555");

        Asserzioni.assertEquals("Il libro \"Moby Dick\" non risulta in prestito", esito, "messaggio di errore inatteso per libro non in prestito");
        Asserzioni.assertEquals(0, stub.getNumeroChiamateSalva(), "non si deve salvare nulla se la restituzione viene rifiutata");
    }

    public void testElencaDisponibiliEsclusoLibroInPrestito() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(
                new Libro("666", "Libro Disponibile", "Autore Uno"),
                new Libro("777", "Libro In Prestito", "Autore Due", false, "Mario Rossi", LocalDate.now())));
        Biblioteca biblioteca = new Biblioteca(stub);

        List<Libro> disponibili = biblioteca.elencaDisponibili();

        Asserzioni.assertEquals(1, disponibili.size(), "solo un libro deve risultare disponibile");
        Asserzioni.assertEquals("666", disponibili.get(0).getIsbn(), "il libro disponibile atteso non corrisponde");
    }

    public void testTrovaPerIsbnCaseInsensitive() {
        GestoreDatiStub stub = new GestoreDatiStub();
        stub.impostaLibriIniziali(List.of(new Libro("ABC123", "Titolo Qualsiasi", "Autore Qualsiasi")));
        Biblioteca biblioteca = new Biblioteca(stub);

        boolean trovato = biblioteca.trovaPerIsbn("abc123").isPresent();

        Asserzioni.assertTrue(trovato, "trovaPerIsbn deve ignorare maiuscole/minuscole");
    }
}
