package biblioteca;

import java.nio.file.Files;
import java.nio.file.Path;

/** Test unitari per {@link Autenticazione}. */
public class AutenticazioneTest {

    public void testCreaUtenteDefaultAllaPrimaEsecuzione() {
        Autenticazione autenticazione = new Autenticazione(TestSupport.percorsoFileTemporaneo("utenti.db"));

        Asserzioni.assertTrue(autenticazione.verificaCredenziali("admin", "admin123"),
                "L'utente admin di default deve essere creato al primo avvio");
    }

    public void testCredenzialiErrateFallisconoIlLogin() {
        Autenticazione autenticazione = new Autenticazione(TestSupport.percorsoFileTemporaneo("utenti.db"));

        Asserzioni.assertFalse(autenticazione.verificaCredenziali("admin", "passwordSbagliata"),
                "Una password errata non deve autenticare");
        Asserzioni.assertFalse(autenticazione.verificaCredenziali("utenteInesistente", "admin123"),
                "Uno username inesistente non deve autenticare");
    }

    public void testLaPasswordNonEMaiSalvataInChiaro() throws Exception {
        Path file = TestSupport.percorsoFileTemporaneo("utenti.db");
        new Autenticazione(file);

        String contenuto = Files.readString(file);

        Asserzioni.assertFalse(contenuto.contains("admin123"),
                "Il file delle credenziali non deve contenere la password in chiaro");
    }
}
