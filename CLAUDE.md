# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

- **Linguaggio:** Java 17 (usa switch expressions, text block, `var` dove utile).
- **Nessun framework esterno** (no Spring, no JPA/Hibernate, no librerie di terze parti).
- **Nessun build tool** (no Maven/Gradle): compilazione ed esecuzione dirette con `javac`/`java`.
- **Nessun Docker** o altra containerizzazione.
- **Persistenza:** file di testo semplici usati come "database" (nessun DB reale, nessun JDBC).

## Comandi

Compilazione:
```bash
javac -d out src/biblioteca/*.java
```

Esecuzione:
```bash
java -cp out biblioteca.Main
```

Non ci sono linter configurati in questo progetto.

## Verifica automatica pre-commit

`.claude/agents/biblioteca-qa.md` definisce un subagent che compila il
progetto, esegue la suite di test in `test/biblioteca/` e simula il flusso
console end-to-end. `.claude/settings.json` lo richiama tramite un hook
`PreToolUse` su `Bash` filtrato con `if: "Bash(git commit *)"`: prima di
ogni `git commit` in questa repo, l'hook legge le istruzioni dell'agent e
blocca il commit se compilazione, test o simulazione falliscono. Dipende
dall'esistenza di `test/biblioteca/` (TestRunner incluso): se quella
cartella non è ancora presente sul branch, l'hook fallirà.
Test (compilazione congiunta di sorgenti e test, poi esecuzione del runner):
```bash
javac -d out-test src/biblioteca/*.java test/biblioteca/*.java
java -cp out-test biblioteca.TestRunner
```

Non ci sono linter configurati in questo progetto. I test non usano un
framework esterno (niente JUnit): sono classi in puro Java con metodi
`test*` scoperti via reflection da `TestRunner` (vedi `test/biblioteca/`).

## Struttura cartelle

```
src/biblioteca/     unico package Java del progetto
  Libro.java          modello dati
  GestoreDati.java     persistenza libri
  Autenticazione.java  persistenza/verifica credenziali
  Biblioteca.java       logica applicativa
  Main.java             entry point e UI console
data/                creata a runtime (non versionata), contiene i "database":
  utenti.db             credenziali bibliotecario (username;hashSHA256Password)
  libri.db              libri (isbn;titolo;autore;disponibile;prestatoA;dataPrestito)
out/                  output di compilazione (non versionato)
test/biblioteca/     test unitari, stessa struttura del package sotto test
  Asserzioni.java       asserzioni minimali (assertEquals/assertTrue/...)
  TestSupport.java       utilità comune (file/cartelle temporanee)
  TestRunner.java         scopre ed esegue i metodi `test*` via reflection
  *Test.java              una classe di test per ciascuna classe di dominio
out-test/            output di compilazione di sorgenti+test (non versionato)
README.md            istruzioni utente (compilazione, esecuzione, credenziali default)
```

## Architettura

Applicazione console a livelli, senza dependency injection o interfacce: ogni
classe è concreta e istanziata direttamente da `Main`.

- `Main` gestisce solo login (via `Autenticazione`) e il menu console; non contiene logica di dominio.
- `Biblioteca` è il service layer: tiene in memoria la `List<Libro>` (caricata all'avvio da `GestoreDati`) ed espone le operazioni di business (aggiungi, cerca, presta, restituisci). Ogni operazione che modifica lo stato richiama immediatamente `GestoreDati.salvaLibri` per persistere su file — non esiste un salvataggio differito o un buffer separato.
- `GestoreDati` e `Autenticazione` sono gli unici punti che toccano il filesystem (`Path` passati dal `Main`). Ognuno gestisce un solo file, con un proprio formato a campi separati da `;` e valore sentinella `"-"` per i campi assenti.
- `Libro` è l'unico modello: **l'ISBN è la chiave univoca/primary key** in tutto il sistema (non esiste un id numerico separato). Lo stato di prestito (`disponibile`, `prestatoA`, `dataPrestito`) vive dentro l'istanza di `Libro` stessa, non in un'entità "Prestito" separata.
- Le password non sono mai salvate in chiaro: `Autenticazione` calcola l'hash SHA-256 sia in scrittura (creazione utente default `admin`/`admin123` al primo avvio) sia in lettura (verifica login).

## Convenzioni di naming

- Vocabolario di dominio in **italiano** per classi e metodi pubblici (`Libro`, `Biblioteca`, `prestaLibro`, `restituisciLibro`, `cercaPerTitolo`, `cercaPerAutore`, `trovaPerIsbn`, `elencaDisponibili`); solo termini tecnici generici (getter/setter, `toString`) restano in inglese.
- Classi in `PascalCase`, metodi e campi in `camelCase`, package unico `biblioteca` (minuscolo, senza sotto-package).
- File dati con estensione `.db` anche se sono testo semplice, per segnalare che fungono da storage persistente.

## Regole obbligatorie

- Non introdurre framework esterni, librerie di terze parti, build tool (Maven/Gradle) o Docker: il progetto deve restare compilabile con il solo JDK 17 tramite `javac`/`java`.
- Non sostituire la persistenza a file con un database reale (JDBC, SQLite, ecc.): il "db" deve rimanere un file di testo leggibile, gestito da `GestoreDati`/`Autenticazione`.
- Non salvare mai password in chiaro: qualsiasi nuova credenziale deve passare per hashing (SHA-256 o superiore) come già fatto in `Autenticazione`.
- Mantenere il numero di classi minimo: nuove funzionalità vanno aggiunte alle classi esistenti (`Biblioteca` per la logica, `GestoreDati` per la persistenza libri) a meno che non rappresentino un concetto di dominio realmente nuovo.
- L'ISBN resta l'identificatore univoco dei libri: non aggiungere un id numerico parallelo.
- Nuovi test vanno scritti in `test/biblioteca/` seguendo lo stesso stile (metodi `test*`, asserzioni tramite `Asserzioni`, nessun JUnit/framework esterno) e registrati nell'array `CLASSI_DI_TEST` di `TestRunner`.
