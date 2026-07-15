/**
 * Applicazione console per la gestione di una piccola biblioteca.
 *
 * <p>Il flusso applicativo è: {@link biblioteca.Main} gestisce il login del
 * bibliotecario tramite {@link biblioteca.Autenticazione} e il menu console;
 * {@link biblioteca.Biblioteca} contiene la logica di dominio (inserimento,
 * ricerca, prestito, restituzione) operando su istanze di
 * {@link biblioteca.Libro}; {@link biblioteca.GestoreDati} persiste i libri
 * su un semplice file di testo, usato come database.
 *
 * <p>Non sono utilizzati framework esterni, build tool o database reali:
 * l'unica dipendenza è il JDK 17.
 */
package biblioteca;
