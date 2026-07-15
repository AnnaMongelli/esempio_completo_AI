package biblioteca;

import java.lang.reflect.Method;

/**
 * Runner di test minimale, senza dipendenze esterne: esegue tutti i metodi
 * pubblici senza parametri il cui nome inizia con "test" nelle classi di
 * test registrate, stampando un riepilogo PASS/FAIL.
 */
public class TestRunner {

    private static final Class<?>[] CLASSI_DI_TEST = {
            LibroTest.class,
            GestoreDatiTest.class,
            AutenticazioneTest.class,
            BibliotecaTest.class,
            BibliotecaMockTest.class
    };

    public static void main(String[] args) throws ReflectiveOperationException {
        int eseguiti = 0;
        int falliti = 0;

        for (Class<?> classeTest : CLASSI_DI_TEST) {
            Object istanza = classeTest.getDeclaredConstructor().newInstance();
            for (Method metodo : classeTest.getMethods()) {
                if (!metodo.getName().startsWith("test") || metodo.getParameterCount() != 0) {
                    continue;
                }
                eseguiti++;
                String nomeTest = classeTest.getSimpleName() + "." + metodo.getName();
                try {
                    metodo.invoke(istanza);
                    System.out.println("PASS  " + nomeTest);
                } catch (Exception e) {
                    falliti++;
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    System.out.println("FAIL  " + nomeTest + " - " + causa.getMessage());
                }
            }
        }

        System.out.println();
        System.out.println("Eseguiti: " + eseguiti + ", falliti: " + falliti);
        if (falliti > 0) {
            System.exit(1);
        }
    }
}
