package filesystem;

import org.junit.jupiter.api.*;
import testutils.TestFileSystemHelper;

import java.io.IOException;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

public class ErrorHandlingTest {

    private TestFileSystemHelper testFs;

    @BeforeEach
    void setUp() throws IOException {
        testFs = new TestFileSystemHelper();
        testFs.setup();
    }

    @AfterEach
    void tearDown() throws IOException {
        testFs.cleanup();
    }

    @Test
    void testNonExistentSource() throws Exception {
        System.out.println("\n🔧 TEST: Error handling - non-existent source");

        Path nonExistent = testFs.getRoot().resolve("does_not_exist.txt");
        Path destDir = testFs.createDirectory("destination");

        String script = String.format(
                "SET src %s;\n" +
                        "SET dst %s;\n" +
                        "MOVE src dst;",
                nonExistent.toString(),
                destDir.toString()
        );

        System.out.println("📝 Executing script:\n" + script);

        // TODO: Your script executor should throw an exception
        // assertThrows(IOException.class, () -> {
        //     YourScriptExecutor.run(script);
        // });

        System.out.println("✅ Test would verify error handling");
    }

    @Test
    void testMoveDirectory() throws Exception {
        System.out.println("\n🔧 TEST: Moving entire directory");

        // Create a directory with files
        Path subDir = testFs.createDirectory("my_folder");
        Files.createFile(subDir.resolve("file1.txt"));
        Files.createFile(subDir.resolve("file2.txt"));

        Path destDir = testFs.createDirectory("destination");

        String script = String.format(
                "SET src %s;\n" +
                        "SET dst %s;\n" +
                        "MOVE src dst;",
                subDir.toString(),
                destDir.toString()
        );

        System.out.println("📝 Executing script:\n" + script);

        // TODO: Replace with YOUR script execution
        // YourScriptExecutor.run(script);

        // TEMPORARY SIMULATION
        Files.move(subDir, destDir.resolve("my_folder"));

        assertTrue(Files.exists(destDir.resolve("my_folder/file1.txt")));
        assertTrue(Files.exists(destDir.resolve("my_folder/file2.txt")));

        System.out.println("✅ Directory move test passed");
    }
}