package biblioteca;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Punto di ingresso dell'applicazione: gestisce il login del bibliotecario
 * e il menu delle operazioni sulla biblioteca.
 */
public class Main {

    private static final Path CARTELLA_DATI = Path.of("data");
    private static final int TENTATIVI_LOGIN_MASSIMI = 3;

    /**
     * Avvia l'applicazione: richiede il login del bibliotecario e, se
     * riuscito, mostra il menu delle operazioni sulla biblioteca.
     *
     * @param args non utilizzati
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        creaCartellaDatiSeNecessario();

        Autenticazione autenticazione = new Autenticazione(CARTELLA_DATI.resolve("utenti.db"));
        if (!eseguiLogin(scanner, autenticazione)) {
            System.out.println("Numero massimo di tentativi raggiunto. Uscita.");
            return;
        }

        Biblioteca biblioteca = new Biblioteca(new GestoreDati(CARTELLA_DATI.resolve("libri.db")));
        mostraMenu(scanner, biblioteca);

        scanner.close();
    }

    private static void creaCartellaDatiSeNecessario() {
        try {
            java.nio.file.Files.createDirectories(CARTELLA_DATI);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("Impossibile creare la cartella dati", e);
        }
    }

    private static boolean eseguiLogin(Scanner scanner, Autenticazione autenticazione) {
        for (int tentativo = 1; tentativo <= TENTATIVI_LOGIN_MASSIMI; tentativo++) {
            System.out.println("=== Accesso bibliotecario (tentativo " + tentativo + "/" + TENTATIVI_LOGIN_MASSIMI + ") ===");
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();

            if (autenticazione.verificaCredenziali(username, password)) {
                System.out.println("Accesso riuscito. Benvenuto/a, " + username + "!\n");
                return true;
            }
            System.out.println("Credenziali non valide.\n");
        }
        return false;
    }

    private static void mostraMenu(Scanner scanner, Biblioteca biblioteca) {
        boolean continua = true;
        while (continua) {
            System.out.println("""
                    ==== Gestione Biblioteca ====
                    1. Inserisci nuovo libro
                    2. Visualizza tutti i libri
                    3. Cerca un libro
                    4. Presta un libro
                    5. Restituisci un libro
                    6. Visualizza libri disponibili
                    0. Esci
                    """);
            System.out.print("Scelta: ");
            String scelta = scanner.nextLine().trim();

            switch (scelta) {
                case "1" -> inserisciLibro(scanner, biblioteca);
                case "2" -> visualizzaLibri(biblioteca.elencaLibri());
                case "3" -> cercaLibro(scanner, biblioteca);
                case "4" -> prestaLibro(scanner, biblioteca);
                case "5" -> restituisciLibro(scanner, biblioteca);
                case "6" -> visualizzaLibri(biblioteca.elencaDisponibili());
                case "0" -> {
                    System.out.println("Arrivederci!");
                    continua = false;
                }
                default -> System.out.println("Scelta non valida, riprova.\n");
            }
        }
    }

    private static void inserisciLibro(Scanner scanner, Biblioteca biblioteca) {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Titolo: ");
        String titolo = scanner.nextLine().trim();
        System.out.print("Autore: ");
        String autore = scanner.nextLine().trim();

        boolean aggiunto = biblioteca.aggiungiLibro(new Libro(isbn, titolo, autore));
        if (aggiunto) {
            System.out.println("Libro aggiunto correttamente.\n");
        } else {
            System.out.println("Esiste gia' un libro con questo ISBN.\n");
        }
    }

    private static void visualizzaLibri(List<Libro> libri) {
        if (libri.isEmpty()) {
            System.out.println("Nessun libro da visualizzare.\n");
            return;
        }
        libri.forEach(System.out::println);
        System.out.println();
    }

    private static void cercaLibro(Scanner scanner, Biblioteca biblioteca) {
        System.out.println("""
                Cerca per:
                1. Titolo
                2. Autore
                3. ISBN
                """);
        System.out.print("Scelta: ");
        String scelta = scanner.nextLine().trim();

        System.out.print("Testo da cercare: ");
        String testo = scanner.nextLine().trim();

        List<Libro> risultati = switch (scelta) {
            case "1" -> biblioteca.cercaPerTitolo(testo);
            case "2" -> biblioteca.cercaPerAutore(testo);
            case "3" -> biblioteca.trovaPerIsbn(testo).map(List::of).orElse(List.of());
            default -> List.of();
        };

        if (risultati.isEmpty()) {
            System.out.println("Nessun risultato trovato.\n");
        } else {
            visualizzaLibri(risultati);
        }
    }

    private static void prestaLibro(Scanner scanner, Biblioteca biblioteca) {
        System.out.print("ISBN del libro da prestare: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Nome della persona a cui viene prestato: ");
        String nomePrestatario = scanner.nextLine().trim();

        System.out.println(biblioteca.prestaLibro(isbn, nomePrestatario) + "\n");
    }

    private static void restituisciLibro(Scanner scanner, Biblioteca biblioteca) {
        System.out.print("ISBN del libro da restituire: ");
        String isbn = scanner.nextLine().trim();

        System.out.println(biblioteca.restituisciLibro(isbn) + "\n");
    }
}
