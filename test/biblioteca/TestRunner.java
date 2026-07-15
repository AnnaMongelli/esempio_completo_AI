package biblioteca;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Runner minimale: istanzia ogni classe elencata in CLASSI_DI_TEST tramite reflection
 * ed esegue tutti i suoi metodi pubblici il cui nome inizia per "test" e senza parametri.
 */
public class TestRunner {

    private static final Class<?>[] CLASSI_DI_TEST = {
            BibliotecaTest.class
    };

    public static void main(String[] args) throws Exception {
        int eseguiti = 0;
        int falliti = 0;

        for (Class<?> classeDiTest : CLASSI_DI_TEST) {
            Object istanza = classeDiTest.getDeclaredConstructor().newInstance();
            Method[] metodi = classeDiTest.getMethods();
            Arrays.sort(metodi, Comparator.comparing(Method::getName));

            for (Method metodo : metodi) {
                boolean isMetodoDiTest = metodo.getName().startsWith("test") && metodo.getParameterCount() == 0;
                if (!isMetodoDiTest) {
                    continue;
                }
                eseguiti++;
                String nomeCompleto = classeDiTest.getSimpleName() + "." + metodo.getName();
                try {
                    metodo.invoke(istanza);
                    System.out.println("PASS " + nomeCompleto);
                } catch (InvocationTargetException e) {
                    falliti++;
                    Throwable causa = e.getCause();
                    System.out.println("FAIL " + nomeCompleto + ": " + causa.getMessage());
                }
            }
        }

        System.out.println("Eseguiti: " + eseguiti + ", falliti: " + falliti);
    }
}
