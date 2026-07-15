package biblioteca;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Sostituto scritto a mano di GestoreDati per i test di Biblioteca: non tocca il filesystem.
 * caricaLibri() restituisce lo stato configurato con impostaLibriIniziali (equivalente di
 * when(...).thenReturn(...)); salvaLibri() registra le chiamate ricevute in modo che i test
 * possano verificarle (equivalente di verify(...)).
 */
public class GestoreDatiStub extends GestoreDati {

    private List<Libro> libriDaRestituire = new ArrayList<>();
    private int numeroChiamateSalva = 0;
    private List<Libro> ultimoSalvataggio;

    public GestoreDatiStub() {
        super(Path.of("stub-non-usato.db"));
    }

    /** Configura cosa deve restituire caricaLibri() quando Biblioteca viene istanziata. */
    public void impostaLibriIniziali(List<Libro> libri) {
        this.libriDaRestituire = libri;
    }

    @Override
    public List<Libro> caricaLibri() {
        return new ArrayList<>(libriDaRestituire);
    }

    @Override
    public void salvaLibri(List<Libro> libri) {
        numeroChiamateSalva++;
        ultimoSalvataggio = new ArrayList<>(libri);
    }

    /** @return quante volte Biblioteca ha richiesto un salvataggio, per verificarne le interazioni */
    public int getNumeroChiamateSalva() {
        return numeroChiamateSalva;
    }

    /** @return lo stato dei libri passato all'ultima chiamata di salvaLibri(), o null se mai chiamato */
    public List<Libro> getUltimoSalvataggio() {
        return ultimoSalvataggio;
    }
}
