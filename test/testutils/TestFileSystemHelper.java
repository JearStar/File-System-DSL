package testutils;

import java.nio.file.*;
import java.io.IOException;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class TestFileSystemHelper {
    private Path testRoot;

    public void setup() throws IOException {
        testRoot = Files.createTempDirectory("dsl_test_");
        System.out.println("📁 Test files created in: " + testRoot);
        System.out.println("   (These will be deleted after tests)\n");
    }

    public void cleanup() throws IOException {
        if (testRoot != null && Files.exists(testRoot)) {
            Files.walk(testRoot)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            // Ignore delete errors
                        }
                    });
            System.out.println("🧹 Test files cleaned up");
        }
    }

    public Path getRoot() {
        return testRoot;
    }

    public Path createFile(String name) throws IOException {
        Path file = testRoot.resolve(name);
        Files.createFile(file);
        System.out.println("  Created test file: " + name);
        return file;
    }

    public Path createFile(String name, int sizeInBytes) throws IOException {
        Path file = testRoot.resolve(name);
        try (var out = Files.newOutputStream(file)) {
            byte[] data = new byte[sizeInBytes];
            out.write(data);
        }
        return file;
    }


    public Path createDirectory(String name) throws IOException {
        Path dir = testRoot.resolve(name);
        Files.createDirectories(dir);
        System.out.println("  Created test directory: " + name);
        return dir;
    }

    public void createTestFiles(String... names) throws IOException {
        for (String name : names) {
            createFile(name);
        }
    }

    public boolean fileExists(String path) {
        return Files.exists(testRoot.resolve(path));
    }

    public long countFilesInDirectory(String dirName) throws IOException {
        Path dir = testRoot.resolve(dirName);
        if (Files.exists(dir) && Files.isDirectory(dir)) {
            try (var stream = Files.list(dir)) {
                return stream.count();
            }
        }
        return 0;
    }

    public String getTestScriptsDir() {
        return Paths.get(System.getProperty("user.dir"), "DSLScripts").toString();
    }
}