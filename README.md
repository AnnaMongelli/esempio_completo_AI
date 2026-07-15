# Gestione Biblioteca

Applicazione console in Java 17 per la gestione di una piccola biblioteca.
Nessun framework esterno, nessun Docker: persistenza su semplici file di
testo usati come "database".

## Struttura

```
src/biblioteca/
  Libro.java          modello di un libro (isbn, titolo, autore, stato prestito)
  GestoreDati.java     lettura/scrittura dei libri su file (data/libri.db)
  Autenticazione.java  verifica credenziali bibliotecario (data/utenti.db)
  Biblioteca.java       logica applicativa (aggiungi, cerca, presta, restituisci)
  Main.java             login e menu console

test/biblioteca/
  Asserzioni.java       asserzioni minimali usate dai test
  TestSupport.java       utilità comune (file temporanei)
  TestRunner.java         esegue i test e stampa il riepilogo PASS/FAIL
  LibroTest.java, GestoreDatiTest.java, AutenticazioneTest.java, BibliotecaTest.java
```

Alla prima esecuzione viene creata la cartella `data/` con:
- `utenti.db`: contiene l'utente bibliotecario di default
  - **username:** `admin`
  - **password:** `admin123`
  (la password è salvata come hash SHA-256, non in chiaro)
- `libri.db`: creato vuoto e popolato via applicazione

## Compilazione

```bash
javac -d out src/biblioteca/*.java
```

## Esecuzione

```bash
java -cp out biblioteca.Main
```

## Documentazione Javadoc

Il codice è documentato con commenti Javadoc su classi e metodi pubblici.
Per generare la documentazione HTML in `docs/`:

```bash
javadoc -d docs -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -author -version src/biblioteca/*.java
```

Apri poi `docs/index.html` nel browser. La cartella `docs/` non è versionata
(va rigenerata quando serve, come `out/`).

## Test unitari

I test si trovano in `test/biblioteca/`, in puro Java senza framework
esterni (nessun JUnit): usano un'unica classe di asserzioni (`Asserzioni`)
e un runner basato su reflection (`TestRunner`) che esegue tutti i metodi
`test*` delle classi di test e stampa un riepilogo PASS/FAIL.

Compilazione ed esecuzione (sorgenti e test insieme):

```bash
javac -d out-test src/biblioteca/*.java test/biblioteca/*.java
java -cp out-test biblioteca.TestRunner
```

## Funzionalità

1. Inserire un nuovo libro (isbn, titolo, autore)
2. Visualizzare tutti i libri
3. Cercare un libro per titolo, autore o ISBN
4. Prestare un libro (indicando a chi)
5. Restituire un libro
6. Visualizzare solo i libri disponibili

L'accesso è consentito solo dopo il login del bibliotecario (massimo 3
tentativi).
