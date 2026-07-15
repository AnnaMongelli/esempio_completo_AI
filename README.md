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

## Funzionalità

1. Inserire un nuovo libro (isbn, titolo, autore)
2. Visualizzare tutti i libri
3. Cercare un libro per titolo, autore o ISBN
4. Prestare un libro (indicando a chi)
5. Restituire un libro
6. Visualizzare solo i libri disponibili

L'accesso è consentito solo dopo il login del bibliotecario (massimo 3
tentativi).
