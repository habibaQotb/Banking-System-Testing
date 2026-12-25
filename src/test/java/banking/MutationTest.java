package banking;

import org.junit.jupiter.api.Test;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Runs every AccountTest case against the original Account and against each mutant,
 * then prints which tests killed which mutant and the mutation score.
 *
 * AccountTest always creates a class named Account. So each mutant (AccountM1, AccountM2, ...)
 * is compiled under the name Account and loaded in place of the original.
 *
 * Run only this class with: mvn test "-Dtest=MutationTest"
 */
public class MutationTest {
    private static final Path SOURCES = Path.of("src", "main", "java", "banking");
    private static final int MUTANTS = 11;

    @Test void allMutantsAreKilled() throws Exception {
        List<String> onOriginal = failingTests(Files.readString(SOURCES.resolve("Account.java")));
        System.out.println("Original: " + (onOriginal.isEmpty() ? "all tests pass" : "FAILED " + onOriginal));
        assertTrue(onOriginal.isEmpty(), "The suite must pass on the original: " + onOriginal);

        List<String> survived = new ArrayList<>();
        for (int i = 1; i <= MUTANTS; i++) {
            String name = "AccountM" + i;
            String source = Files.readString(SOURCES.resolve("mutants").resolve(name + ".java"))
                    .replace("package banking.mutants;", "package banking;")
                    .replaceAll("\\b" + name + "\\b", "Account");
            List<String> killers = failingTests(source);
            if (killers.isEmpty()) survived.add("M" + i);
            System.out.println("M" + i + ": " + (killers.isEmpty() ? "SURVIVED" : "KILLED by " + String.join(", ", killers)));
        }

        int killed = MUTANTS - survived.size();
        System.out.println("Mutation score: 100 * " + killed + " / (" + MUTANTS + " - 0) = "
                + Math.round(1000.0 * killed / MUTANTS) / 10.0 + "%");
        assertTrue(survived.isEmpty(), "Survived: " + survived);
    }

    /** Runs AccountTest with the given Account source and returns the names of the tests that fail. */
    private static List<String> failingTests(String accountSource) throws Exception {
        Path dir = Files.createTempDirectory("mutant");
        Path source = dir.resolve("Account.java");
        Path compiled = dir.resolve("banking").resolve("Account.class");
        try {
            Files.writeString(source, accountSource);
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            assertNotNull(compiler, "A JDK is needed to compile the mutants");
            assertEquals(0, compiler.run(null, null, null, "-d", dir.toString(), source.toString()), "Mutant must compile");

            Class<?> suite = new MutantLoader(Files.readAllBytes(compiled)).loadClass("banking.AccountTest");
            Constructor<?> constructor = suite.getDeclaredConstructor();
            constructor.setAccessible(true);
            List<String> failing = new ArrayList<>();
            int executed = 0;
            for (Method test : suite.getDeclaredMethods()) {
                if (!test.isAnnotationPresent(Test.class)) continue;
                executed++;
                test.setAccessible(true);
                try {
                    test.invoke(constructor.newInstance());
                } catch (InvocationTargetException e) {
                    if (!(e.getCause() instanceof AssertionError)) throw e;
                    failing.add(test.getName().split("_")[0]);
                }
            }
            assertTrue(executed > 0, "No AccountTest cases were found");
            Collections.sort(failing);
            return failing;
        } finally {
            Files.deleteIfExists(compiled);
            Files.deleteIfExists(compiled.getParent());
            Files.deleteIfExists(source);
            Files.deleteIfExists(dir);
        }
    }

    /** Loads AccountTest again, but gives it the mutant instead of the real Account. */
    private static class MutantLoader extends ClassLoader {
        private final byte[] account;

        MutantLoader(byte[] account) {
            super(MutationTest.class.getClassLoader());
            this.account = account;
        }

        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            Class<?> loaded = findLoadedClass(name);
            if (loaded != null) return loaded;
            if (name.equals("banking.Account")) return defineClass(name, account, 0, account.length);
            if (name.equals("banking.AccountTest")) {
                try (InputStream in = getParent().getResourceAsStream("banking/AccountTest.class")) {
                    byte[] bytes = in.readAllBytes();
                    return defineClass(name, bytes, 0, bytes.length);
                } catch (IOException e) {
                    throw new ClassNotFoundException(name, e);
                }
            }
            return super.loadClass(name, resolve);
        }
    }
}
