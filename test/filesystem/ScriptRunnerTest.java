package filesystem;

import main.Main;
import org.junit.jupiter.api.*;
import testutils.TestFileSystemHelper;
import java.nio.file.*;
import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

public class ScriptRunnerTest {

    private TestFileSystemHelper testFs;
    private ByteArrayOutputStream outContent;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() throws IOException {
        testFs = new TestFileSystemHelper();
        testFs.setup();

        // Capture System.out to verify output if needed
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void tearDown() throws IOException {
        testFs.cleanup();
        System.setOut(originalOut);
    }

    /**
     * Helper method to run your script with the given filename
     * This calls YOUR main method exactly as it would be called from command line
     */
    private void runScript(String scriptFilePath) throws Exception {
        // Calls main method with the script file as argument
        Main.main(new String[]{scriptFilePath});
    }

    /**
     * Helper to create a script file with replaced placeholders
     */
    private Path createTestScript(String templateFileName, String... replacements)
            throws IOException {

        // Read the template script
        Path templatePath = Paths.get(testFs.getTestScriptsDir(), templateFileName);
        String content = Files.readString(templatePath);

        // Apply replacements (expects pairs of "{{PLACEHOLDER}}", "value")
        for (int i = 0; i < replacements.length; i += 2) {
            content = content.replace(replacements[i], replacements[i + 1]);
        }

        // Write to a temporary script file in our test directory
        Path tempScript = testFs.getRoot().resolve("test_" + templateFileName);
        Files.writeString(tempScript, content);

        System.out.println("📝 Created test script: " + tempScript);
        System.out.println("Content:\n" + content);

        return tempScript;
    }

    @Test
    void testSizeCondition() throws Exception {
        // Create files
        Path smallFile = testFs.createFile("small.txt", 100); // 100 bytes
        Path largeFile = testFs.createFile("large.txt", 5000); // 5 KB

        // Create a directory in the source
        Path dirToMove = testFs.createDirectory("dir_to_move");
        // Add a file inside it
        Path insideFile = testFs.createFile("dir_to_move/inside.txt", 2000);

        Path destDir = testFs.createDirectory("large_files");

        Path scriptFile = createTestScript("conditional_size.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Assertions
        assertTrue(Files.exists(smallFile), "Small file should NOT be moved");
        assertTrue(Files.exists(destDir.resolve("large.txt")), "Large file should be moved");

        // Directory should also be moved
        assertTrue(Files.exists(destDir.resolve("dir_to_move")), "Directory should be moved");
        assertTrue(Files.exists(destDir.resolve("dir_to_move/inside.txt")), "File inside directory should also be moved");
    }


    @Test
    void testContainsCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with CONTAINS");

        // Create test files
        testFs.createTestFiles(
                "apple.txt",
                "banana.txt",
                "grape_apple.doc",
                "orange.pdf",
                "pineapple.jpg"
        );

        Path destDir = testFs.createDirectory("contains_files");

        // Create the script with placeholders
        Path scriptFile = createTestScript("conditional_contains.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{PATTERN}}", "apple"
        );

        // Run the script
        runScript(scriptFile.toString());

        // Verify: only files containing "apple" should be moved
        assertEquals(3, testFs.countFilesInDirectory("contains_files"),
                "Should have moved 3 files containing 'apple'");
        assertTrue(testFs.fileExists("contains_files/apple.txt"));
        assertTrue(testFs.fileExists("contains_files/grape_apple.doc"));
        assertTrue(testFs.fileExists("contains_files/pineapple.jpg"));

        // Files that don't contain "apple" should remain
        assertTrue(testFs.fileExists("banana.txt"));
        assertTrue(testFs.fileExists("orange.pdf"));

        System.out.println("✅ CONTAINS test passed!");
    }



    @Test
    void testBasicDelete() throws Exception {
        System.out.println("\n🔧 TEST: Basic file delete");

        Path destFile = testFs.createFile("document.txt");

        Path scriptFile = createTestScript("basic_delete.dsl",
                "{{DEST_PATH}}", destFile.toString()
        );

        runScript(scriptFile.toString());

        assertFalse(Files.exists(destFile),
                "File should have been deleted");

        System.out.println("✅ Basic delete test passed!");
    }


    @Test
    void testBasicMove() throws Exception {
        System.out.println("\n🔧 TEST: Basic file move");

        // 1. Create test files
        Path sourceFile = testFs.createFile("document.txt");
        Path destDir = testFs.createDirectory("backup");

        // 2. Create the script file with actual paths
        Path scriptFile = createTestScript("basic_move.dsl",
                "{{SOURCE_PATH}}", sourceFile.toString(),
                "{{DEST_PATH}}", destDir.toString()
        );

        // 3. Run the script using main method
        runScript(scriptFile.toString());

        // 4. Verify the results
        assertTrue(Files.exists(destDir.resolve("document.txt")),
                "File should exist in destination");
        assertFalse(Files.exists(sourceFile),
                "File should not exist in source");

        System.out.println("✅ Basic move test passed!");
    }

    @Test
    void testStartsWithCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with STARTS_WITH");

        // Create test files
        testFs.createTestFiles(
                "move_me.txt",
                "move_this_too.txt",
                "keep_me.jpg",
                "dont_move.pdf",
                "move_also.doc"
        );

        Path destDir = testFs.createDirectory("moved_files");

        // Create script
        Path scriptFile = createTestScript("conditional_starts_with.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{PATTERN}}", "move"
        );

        // Run script
        runScript(scriptFile.toString());

        // Verify - only files starting with "move" should be moved
        assertEquals(3, testFs.countFilesInDirectory("moved_files"),
                "Should have moved 3 files");
        assertTrue(testFs.fileExists("moved_files/move_me.txt"));
        assertTrue(testFs.fileExists("moved_files/move_this_too.txt"));
        assertTrue(testFs.fileExists("moved_files/move_also.doc"));
        assertTrue(testFs.fileExists("keep_me.jpg"),
                "keep_me.jpg should remain in source");
        assertTrue(testFs.fileExists("dont_move.pdf"),
                "dont_move.pdf should remain in source");

        System.out.println("✅ STARTS_WITH test passed!");
    }

    @Test
    void testEndsInCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with ENDS_IN");

        // Create test files
        testFs.createTestFiles(
                "document.txt",
                "notes.txt",
                "image.jpg",
                "data.txt",
                "script.sh",
                "report.pdf"
        );

        Path destDir = testFs.createDirectory("text_files");

        // Create script
        Path scriptFile = createTestScript("conditional_ends_in.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{EXTENSION}}", ".txt"
        );

        // Run script
        runScript(scriptFile.toString());

        // Verify - only .txt files should be moved
        assertEquals(3, testFs.countFilesInDirectory("text_files"),
                "Should have moved 3 .txt files");
        assertTrue(testFs.fileExists("text_files/document.txt"));
        assertTrue(testFs.fileExists("text_files/notes.txt"));
        assertTrue(testFs.fileExists("text_files/data.txt"));
        assertTrue(testFs.fileExists("image.jpg"),
                "image.jpg should remain");
        assertTrue(testFs.fileExists("script.sh"),
                "script.sh should remain");
        assertTrue(testFs.fileExists("report.pdf"),
                "report.pdf should remain");

        System.out.println("✅ ENDS_IN test passed!");
    }

    @Test
    void testDoubleLoop() throws Exception {
        System.out.println("\n🔧 TEST: Double loop move");

        // 1. Create source directories
        Path dir1 = testFs.createDirectory("dir1");
        Path dir2 = testFs.createDirectory("dir2");

        // 2. Add files relative to test root
        Path fileA = testFs.createFile("dir1/fileA.txt");
        Path fileB = testFs.createFile("dir2/fileB.txt");
        Path fileC = testFs.createFile("dir2/fileC.txt");

        // 3. Create the script with placeholders
        Path scriptFile = createTestScript("double_loop.dsl",
                "{{DIR1}}", dir1.toString(),
                "{{DIR2}}", dir2.toString()
        );

        // 4. Run the script
        runScript(scriptFile.toString());

        // 5. Verify results
        // All files should now be in dir1
        assertTrue(Files.exists(dir1.resolve("fileA.txt")), "fileA should remain in dir1");
        assertTrue(Files.exists(dir1.resolve("fileB.txt")), "fileB should have moved to dir1");
        assertTrue(Files.exists(dir1.resolve("fileC.txt")), "fileC should have moved to dir1");

        // dir2 should now be empty
        assertFalse(Files.exists(dir2.resolve("fileB.txt")), "fileB should no longer be in dir2");
        assertFalse(Files.exists(dir2.resolve("fileC.txt")), "fileC should no longer be in dir2");

        System.out.println("✅ Double loop test passed!");
    }
    @Test
    void testIsFileAndIsDirectoryCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with IS_FILE and IS_DIRECTORY");

        // Create a dedicated source directory
        Path srcDir = testFs.createDirectory("src");

        // Create files and directories inside the source
        Path file1 = testFs.createFile("src/file1.txt");
        Path file2 = testFs.createFile("src/file2.log");
        Path dir1 = testFs.createDirectory("src/dir1");
        Path dir2 = testFs.createDirectory("src/dir2");
        Path insideDir = testFs.createFile("src/dir1/inside.txt");

        // Destination directories OUTSIDE the source folder
        Path filesDest = testFs.createDirectory("files_dest");
        Path dirsDest = testFs.createDirectory("dirs_dest");

        // Script content to move files to filesDest and directories to dirsDest
        Path scriptFile = createTestScript("is_file_directory.dsl",
                "{{SRC_DIR}}", srcDir.toString(),
                "{{FILES_DEST}}", filesDest.toString(),
                "{{DIRS_DEST}}", dirsDest.toString()
        );

        // Run the script
        runScript(scriptFile.toString());

        // Assertions for IS_FILE
        assertTrue(Files.exists(filesDest.resolve("file1.txt")), "file1 should have been moved to files_dest");
        assertTrue(Files.exists(filesDest.resolve("file2.log")), "file2 should have been moved to files_dest");

        // Assertions for IS_DIRECTORY
        assertTrue(Files.exists(dirsDest.resolve("dir1")), "dir1 should have been moved to dirs_dest");
        assertTrue(Files.exists(dirsDest.resolve("dir1/inside.txt")), "file inside dir1 should still exist");
        assertTrue(Files.exists(dirsDest.resolve("dir2")), "dir2 should have been moved to dirs_dest");

        // Source directory should no longer contain moved items
        assertFalse(Files.exists(file1), "file1 should no longer be in source");
        assertFalse(Files.exists(dir1), "dir1 should no longer be in source");

        System.out.println("✅ IS_FILE and IS_DIRECTORY test passed!");
    }
    @Test
    void testOrConditionMove() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with OR");

        // Create test files
        testFs.createTestFiles(
                "apple.txt",
                "banana.txt",
                "apricot.doc",
                "cherry.pdf"
        );

        Path destDir = testFs.createDirectory("or_files");

        // Script: move files that END_IN ".txt" OR STARTS_WITH "a"
        Path scriptFile = createTestScript("or_condition.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Verify: files ending with .txt or starting with 'a' are moved
        assertTrue(testFs.fileExists("or_files/apple.txt"));
        assertTrue(testFs.fileExists("or_files/apricot.doc"));
        assertTrue(testFs.fileExists("or_files/banana.txt"));

        // Files that do not match the OR condition should remain
        assertTrue(testFs.fileExists("cherry.pdf"));

        System.out.println("✅ OR condition move test passed!");
    }

    @Test
    void testAndConditionMove() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with AND");

        // Create test files
        testFs.createTestFiles(
                "file1.txt",
                "file2.log",
                "file3.txt",
                "another.txt"
        );

        Path destDir = testFs.createDirectory("and_files");

        // Script: move files that END_IN ".txt" AND STARTS_WITH "file"
        Path scriptFile = createTestScript("and_condition.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Verify: only files that satisfy both conditions are moved
        assertTrue(testFs.fileExists("and_files/file1.txt"));
        assertTrue(testFs.fileExists("and_files/file3.txt"));

        // Files that fail one of the conditions remain
        assertTrue(testFs.fileExists("file2.log"));
        assertTrue(testFs.fileExists("another.txt"));

        System.out.println("✅ AND condition move test passed!");
    }

    @Test
    void testNotConditionMove() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with NOT");

        // Create test files
        testFs.createTestFiles(
                "file1.txt",
                "file2.log",
                "file3.txt",
                "file4.doc"
        );

        Path destDir = testFs.createDirectory("not_files");

        // Script: move files that NOT END_IN ".txt"
        Path scriptFile = createTestScript("not_condition.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Verify: only files NOT ending in .txt are moved
        assertTrue(testFs.fileExists("not_files/file2.log"));
        assertTrue(testFs.fileExists("not_files/file4.doc"));

        // Files ending in .txt remain
        assertTrue(testFs.fileExists("file1.txt"));
        assertTrue(testFs.fileExists("file3.txt"));

        System.out.println("✅ NOT condition move test passed!");
    }

    @Test
    void testComplexBooleanMove() throws Exception {
        System.out.println("\n🔧 TEST: Conditional move with NOT + OR + AND");

        // Create test files
        testFs.createTestFiles(
                "apple.txt",
                "banana.log",
                "apricot.doc",
                "cherry.txt",
                "fileA.txt",
                "fileB.log"
        );

        Path destDir = testFs.createDirectory("complex_files");

        // Script: move files that (NOT END_IN ".txt") OR (STARTS_WITH "a" AND IS_FILE)
        Path scriptFile = createTestScript("complex_condition.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Files moved according to boolean logic
        assertTrue(testFs.fileExists("complex_files/banana.log"));
        assertTrue(testFs.fileExists("complex_files/apricot.doc"));
        assertTrue(testFs.fileExists("complex_files/apple.txt"));
        assertTrue(testFs.fileExists("complex_files/fileB.log")); // ✅ this must be moved

        // Files that do not satisfy condition remain
        assertTrue(testFs.fileExists("cherry.txt"));
        assertTrue(testFs.fileExists("fileA.txt"));


        System.out.println("✅ Complex boolean move test passed!");
    }

    @Test
    void testBasicCopy() throws Exception {
        System.out.println("\n🔧 TEST: Basic file copy");

        Path sourceFile = testFs.createFile("document.txt");
        Path destDir = testFs.createDirectory("backup");

        Path scriptFile = createTestScript("basic_copy.dsl",
                "{{SOURCE_PATH}}", sourceFile.toString(),
                "{{DEST_PATH}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Verify file exists in destination AND source still exists
        assertTrue(Files.exists(destDir.resolve("document.txt")), "File should exist in destination");
        assertTrue(Files.exists(sourceFile), "Source file should still exist");

        System.out.println("✅ Basic copy test passed!");
    }

    @Test
    void testCopyIfEndsIn() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with ENDS_IN");

        testFs.createTestFiles(
                "document.txt",
                "notes.txt",
                "image.jpg",
                "data.txt",
                "script.sh"
        );

        Path destDir = testFs.createDirectory("text_copies");

        Path scriptFile = createTestScript("conditional_ends_in_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{EXTENSION}}", ".txt"
        );

        runScript(scriptFile.toString());

        // Only .txt files copied
        assertTrue(testFs.fileExists("text_copies/document.txt"));
        assertTrue(testFs.fileExists("text_copies/notes.txt"));
        assertTrue(testFs.fileExists("text_copies/data.txt"));

        // Original files still exist
        assertTrue(testFs.fileExists("document.txt"));
        assertTrue(testFs.fileExists("notes.txt"));
        assertTrue(testFs.fileExists("data.txt"));

        // Non-matching files remain unaffected
        assertTrue(testFs.fileExists("image.jpg"));
        assertTrue(testFs.fileExists("script.sh"));

        System.out.println("✅ ENDS_IN copy test passed!");
    }

    @Test
    void testCopyIfContains() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with CONTAINS");

        testFs.createTestFiles(
                "apple.txt",
                "banana.txt",
                "grape_apple.doc",
                "orange.pdf",
                "pineapple.jpg"
        );

        Path destDir = testFs.createDirectory("contains_copies");

        Path scriptFile = createTestScript("conditional_contains_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{PATTERN}}", "apple"
        );

        runScript(scriptFile.toString());

        // Verify files containing "apple" are copied
        assertTrue(testFs.fileExists("contains_copies/apple.txt"));
        assertTrue(testFs.fileExists("contains_copies/grape_apple.doc"));
        assertTrue(testFs.fileExists("contains_copies/pineapple.jpg"));

        // Original files remain
        assertTrue(testFs.fileExists("apple.txt"));
        assertTrue(testFs.fileExists("grape_apple.doc"));
        assertTrue(testFs.fileExists("pineapple.jpg"));

        // Non-matching files remain unaffected
        assertTrue(testFs.fileExists("banana.txt"));
        assertTrue(testFs.fileExists("orange.pdf"));

        System.out.println("✅ CONTAINS copy test passed!");
    }

    @Test
    void testCopyIfOrCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with OR");

        testFs.createTestFiles(
                "apple.txt",
                "banana.txt",
                "apricot.doc",
                "cherry.pdf"
        );

        Path destDir = testFs.createDirectory("or_copies");

        Path scriptFile = createTestScript("or_condition_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Verify OR condition files copied
        assertTrue(testFs.fileExists("or_copies/apple.txt"));
        assertTrue(testFs.fileExists("or_copies/apricot.doc"));
        assertTrue(testFs.fileExists("or_copies/banana.txt"));

        // Original files remain
        assertTrue(testFs.fileExists("apple.txt"));
        assertTrue(testFs.fileExists("apricot.doc"));
        assertTrue(testFs.fileExists("banana.txt"));
        assertTrue(testFs.fileExists("cherry.pdf"));

        System.out.println("✅ OR condition copy test passed!");
    }

    @Test
    void testCopyComplexBoolean() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with NOT + AND + OR");

        testFs.createTestFiles(
                "apple.txt",
                "banana.log",
                "apricot.doc",
                "cherry.txt",
                "fileA.txt",
                "fileB.log"
        );

        Path destDir = testFs.createDirectory("complex_copies");

        Path scriptFile = createTestScript("complex_condition_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Files copied according to boolean logic
        assertTrue(testFs.fileExists("complex_copies/banana.log"));
        assertTrue(testFs.fileExists("complex_copies/apricot.doc"));
        assertTrue(testFs.fileExists("complex_copies/apple.txt"));
        assertTrue(testFs.fileExists("complex_copies/fileB.log"));

        // Original files remain
        assertTrue(testFs.fileExists("apple.txt"));
        assertTrue(testFs.fileExists("banana.log"));
        assertTrue(testFs.fileExists("apricot.doc"));
        assertTrue(testFs.fileExists("cherry.txt"));
        assertTrue(testFs.fileExists("fileA.txt"));
        assertTrue(testFs.fileExists("fileB.log"));

        System.out.println("✅ Complex boolean copy test passed!");
    }

    @Test
    void testCopyIfStartsWith() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with STARTS_WITH");

        testFs.createTestFiles(
                "move_me.txt",
                "move_this_too.txt",
                "keep_me.jpg",
                "dont_move.pdf",
                "move_also.doc"
        );

        Path destDir = testFs.createDirectory("starts_with_copies");

        Path scriptFile = createTestScript("conditional_starts_with_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString(),
                "{{PATTERN}}", "move"
        );

        runScript(scriptFile.toString());

        // Verify - only files starting with "move" are copied
        assertTrue(testFs.fileExists("starts_with_copies/move_me.txt"));
        assertTrue(testFs.fileExists("starts_with_copies/move_this_too.txt"));
        assertTrue(testFs.fileExists("starts_with_copies/move_also.doc"));

        // Original files should remain
        assertTrue(testFs.fileExists("move_me.txt"));
        assertTrue(testFs.fileExists("move_this_too.txt"));
        assertTrue(testFs.fileExists("move_also.doc"));

        // Non-matching files should remain in source
        assertTrue(testFs.fileExists("keep_me.jpg"));
        assertTrue(testFs.fileExists("dont_move.pdf"));

        System.out.println("✅ STARTS_WITH copy test passed!");
    }

    @Test
    void testCopyIfIsFileOrIsDirectory() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with IS_FILE and IS_DIRECTORY");

        Path srcDir = testFs.createDirectory("src_copy");

        // Files and directories inside source
        testFs.createFile("src_copy/file1.txt");
        testFs.createFile("src_copy/file2.log");
        testFs.createDirectory("src_copy/dir1");
        testFs.createDirectory("src_copy/dir2");
        testFs.createFile("src_copy/dir1/inside.txt");

        Path filesDest = testFs.createDirectory("files_dest_copy");
        Path dirsDest = testFs.createDirectory("dirs_dest_copy");

        Path scriptFile = createTestScript("is_file_directory_copy.dsl",
                "{{SRC_DIR}}", srcDir.toString(),
                "{{FILES_DEST}}", filesDest.toString(),
                "{{DIRS_DEST}}", dirsDest.toString()
        );

        runScript(scriptFile.toString());

        // Assertions for files
        assertTrue(testFs.fileExists("files_dest_copy/file1.txt"));
        assertTrue(testFs.fileExists("files_dest_copy/file2.log"));

        // Assertions for directories
        assertTrue(testFs.fileExists("dirs_dest_copy/dir1"));
        assertTrue(testFs.fileExists("dirs_dest_copy/dir1/inside.txt"));
        assertTrue(testFs.fileExists("dirs_dest_copy/dir2"));

        // Original files and directories remain
        assertTrue(testFs.fileExists("src_copy/file1.txt"));
        assertTrue(testFs.fileExists("src_copy/file2.log"));
        assertTrue(testFs.fileExists("src_copy/dir1"));
        assertTrue(testFs.fileExists("src_copy/dir2"));

        System.out.println("✅ IS_FILE and IS_DIRECTORY copy test passed!");
    }

    @Test
    void testCopyIfAndCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with AND");

        testFs.createTestFiles(
                "file1.txt",
                "file2.log",
                "file3.txt",
                "another.txt"
        );

        Path destDir = testFs.createDirectory("and_copies");

        Path scriptFile = createTestScript("and_condition_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Only files satisfying both conditions are copied
        assertTrue(testFs.fileExists("and_copies/file1.txt"));
        assertTrue(testFs.fileExists("and_copies/file3.txt"));

        // Original files remain
        assertTrue(testFs.fileExists("file1.txt"));
        assertTrue(testFs.fileExists("file3.txt"));
        assertTrue(testFs.fileExists("file2.log"));
        assertTrue(testFs.fileExists("another.txt"));

        System.out.println("✅ AND condition copy test passed!");
    }

    @Test
    void testCopyIfNotCondition() throws Exception {
        System.out.println("\n🔧 TEST: Conditional copy with NOT");

        testFs.createTestFiles(
                "file1.txt",
                "file2.log",
                "file3.txt",
                "file4.doc"
        );

        Path destDir = testFs.createDirectory("not_copies");

        Path scriptFile = createTestScript("not_condition_copy.dsl",
                "{{SOURCE_DIR}}", testFs.getRoot().toString(),
                "{{DEST_DIR}}", destDir.toString()
        );

        runScript(scriptFile.toString());

        // Only files NOT ending in .txt are copied
        assertTrue(testFs.fileExists("not_copies/file2.log"));
        assertTrue(testFs.fileExists("not_copies/file4.doc"));

        // Original files remain
        assertTrue(testFs.fileExists("file1.txt"));
        assertTrue(testFs.fileExists("file3.txt"));
        assertTrue(testFs.fileExists("file2.log"));
        assertTrue(testFs.fileExists("file4.doc"));

        System.out.println("✅ NOT condition copy test passed!");
    }


}