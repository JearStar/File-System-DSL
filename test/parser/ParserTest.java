package parser;

import ast.*;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    @Test
    void setFile() {
        String input = "SET VAR foo FILE bar/file.txt;";

        Set set = new Set(new Name("foo"), new Filepath("bar/file.txt"));
        Program expectedAST = new Program(List.of(set));

        assertAST(expectedAST, input);
    }
    @Test
    void setDir() {
        String input = "SET VAR foo DIR bar/;";

        Set set = new Set(new Name("foo"), new Directory("bar/"));
        Program expectedAST = new Program(List.of(set));

        assertAST(expectedAST, input);
    }

    @Test
    void setVar() {
        String input = "SET VAR foo FILE file.txt;" +
                "SET VAR bar VAR foo;";

        Set setFoo = new Set(new Name("foo"), new Filepath("file.txt"));
        Set setBar = new Set(new Name("bar"), new Name("foo"));
        Program expectedAST = new Program(List.of(setFoo, setBar));

        assertAST(expectedAST, input);
    }

    @Test
    void moveFile() {
        String input = "MOVE FILE text.txt DIR foo/;";

        Filepath filepath = new Filepath("text.txt");
        Directory directory = new Directory("foo/");
        Move move = new Move(filepath, directory);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveDir() {
        String input = "MOVE DIR foo/ DIR bar/;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        Move move = new Move(foo, bar);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveVar() {
        String input = "SET VAR foo DIR foo/;" +
                "MOVE VAR foo DIR bar/;";

        Name foo = new Name("foo");
        Directory fooDir = new Directory("foo/");
        Set set = new Set(foo, fooDir);
        Directory barDir = new Directory("bar/");
        Move move = new Move(foo, barDir);
        Program expectedAST = new Program(List.of(set, move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveToVar() {
        String input = "SET VAR foo DIR foo/;" +
                "MOVE FILE text.txt VAR foo;";

        Filepath filepath = new Filepath("text.txt");
        Name foo = new Name("foo");
        Directory directory = new Directory("foo/");
        Set set = new Set(foo, directory);
        Move move = new Move(filepath, foo);
        Program expectedAST = new Program(List.of(set, move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfEndsIn() {
        String input = "MOVE DIR foo/ DIR bar/ IF ENDS_IN .txt;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        EndsIn cond = new EndsIn(new Name(".txt"));
        Move move = new Move(foo, bar, cond);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfStartsWith() {
        String input = "MOVE DIR foo/ DIR bar/ IF STARTS_WITH t;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        StartsWith cond = new StartsWith(new Name("t"));
        Move move = new Move(foo, bar, cond);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfContains() {
        String input = "MOVE DIR foo/ DIR bar/ IF CONTAINS text;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        Contains cond = new Contains(new Name("text"));
        Move move = new Move(foo, bar, cond);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void copyFile() {
        String input = "COPY FILE text.txt DIR foo/;";

        Filepath filepath = new Filepath("text.txt");
        Directory directory = new Directory("foo/");
        Copy copy = new Copy(filepath, directory);
        Program expectedAST = new Program(List.of(copy));

        assertAST(expectedAST, input);
    }

    @Test
    void copyDir() {
        String input = "COPY DIR foo/ DIR bar/;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        Copy copy = new Copy(foo, bar);
        Program expectedAST = new Program(List.of(copy));

        assertAST(expectedAST, input);
    }

    @Test
    void copyVar() {
        String input = "SET VAR foo DIR foo/;" +
                "COPY VAR foo DIR bar/;";

        Name foo = new Name("foo");
        Directory fooDir = new Directory("foo/");
        Set set = new Set(foo, fooDir);
        Directory bar = new Directory("bar/");
        Copy copy = new Copy(foo, bar);
        Program expectedAST = new Program(List.of(set, copy));

        assertAST(expectedAST, input);
    }

    @Test
    void copyIfEndsIn() {
        String input = "COPY FILE foo.txt DIR bar/ IF ENDS_IN .txt;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");
        EndsIn cond = new EndsIn(new Name(".txt"));
        Copy copy = new Copy(file, dir, cond);
        Program expectedAST = new Program(List.of(copy));

        assertAST(expectedAST, input);
    }

    @Test
    void copyIfComplexCondition() {
        String input = "COPY FILE foo.txt DIR bar/ IF NOT ENDS_IN .txt OR STARTS_WITH f AND IS_FILE;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");

        EndsIn ends = new EndsIn(new Name(".txt"));
        NotCondition notEnds = new NotCondition(ends);
        StartsWith starts = new StartsWith(new Name("f"));
        IsFile isFile = new IsFile();
        AndCondition andCond = new AndCondition(starts, isFile);
        OrCondition orCond = new OrCondition(notEnds, andCond);

        Copy copy = new Copy(file, dir, orCond);

        Program expectedAST = new Program(List.of(copy));
        assertAST(expectedAST, input);
    }


    @Test
    void deleteFile() {
        String input = "DELETE FILE bar/file.txt;";

        Delete delete = new Delete(new Filepath("bar/file.txt"));
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }
    @Test
    void deleteDir() {
        String input = "DELETE DIR bar/;";

        Delete delete = new Delete(new Directory("bar/"));
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteVar() {
        String input = "SET VAR foo FILE file.txt;" +
                "DELETE VAR foo;";

        Name foo = new Name("foo");
        Set set = new Set(foo, new Filepath("file.txt"));
        Delete delete = new Delete(foo);
        Program expectedAST = new Program(List.of(set, delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfEndsIn() {
        String input = "DELETE DIR bar/ IF ENDS_IN .txt;";

        EndsIn cond = new EndsIn(new Name(".txt"));
        Delete delete = new Delete(new Directory("bar/"), cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfStartsWith() {
        String input = "DELETE DIR bar/ IF STARTS_WITH t;";

        StartsWith cond = new StartsWith(new Name("t"));
        Delete delete = new Delete(new Directory("bar/"), cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfContains() {
        String input = "DELETE DIR bar/ IF CONTAINS text;";

        Contains cond = new Contains(new Name("text"));
        Delete delete = new Delete(new Directory("bar/"), cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfSize() {
        String input = "DELETE FILE temp.txt IF SIZE > 1024;";

        Size cond = new Size(Size.Comparator.GT, 1024);
        Delete delete = new Delete(new Filepath("temp.txt"), cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfIsFile() {
        String input = "MOVE DIR foo/ DIR bar/ IF IS_FILE;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        IsFile cond = new IsFile();
        Move move = new Move(foo, bar, cond);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfIsDirectory() {
        String input = "MOVE DIR foo/ DIR bar/ IF IS_DIRECTORY;";

        Directory foo = new Directory("foo/");
        Directory bar = new Directory("bar/");
        IsDirectory cond = new IsDirectory();
        Move move = new Move(foo, bar, cond);
        Program expectedAST = new Program(List.of(move));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfIsFile() {
        String input = "DELETE DIR foo/ IF IS_FILE;";

        Directory foo = new Directory("foo/");
        IsFile cond = new IsFile();
        Delete delete = new Delete(foo, cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void deleteIfIsDirectory() {
        String input = "DELETE DIR foo/ IF IS_DIRECTORY;";

        Directory foo = new Directory("foo/");
        IsDirectory cond = new IsDirectory();
        Delete delete = new Delete(foo, cond);
        Program expectedAST = new Program(List.of(delete));

        assertAST(expectedAST, input);
    }

    @Test
    void moveIfOrCondition() {
        String input = "MOVE FILE foo.txt DIR bar/ IF ENDS_IN .txt OR STARTS_WITH f;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");
        EndsIn ends = new EndsIn(new Name(".txt"));
        StartsWith starts = new StartsWith(new Name("f"));
        OrCondition cond = new OrCondition(ends, starts);
        Move move = new Move(file, dir, cond);

        Program expectedAST = new Program(List.of(move));
        assertAST(expectedAST, input);
    }

    @Test
    void moveIfAndCondition() {
        String input = "MOVE FILE foo.txt DIR bar/ IF ENDS_IN .txt AND STARTS_WITH f;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");
        EndsIn ends = new EndsIn(new Name(".txt"));
        StartsWith starts = new StartsWith(new Name("f"));
        AndCondition cond = new AndCondition(ends, starts);
        Move move = new Move(file, dir, cond);

        Program expectedAST = new Program(List.of(move));
        assertAST(expectedAST, input);
    }

    @Test
    void moveIfNotCondition() {
        String input = "MOVE FILE foo.txt DIR bar/ IF NOT ENDS_IN .txt;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");
        EndsIn ends = new EndsIn(new Name(".txt"));
        NotCondition cond = new NotCondition(ends);
        Move move = new Move(file, dir, cond);

        Program expectedAST = new Program(List.of(move));
        assertAST(expectedAST, input);
    }

    @Test
    void moveIfComplexCondition() {
        String input = "MOVE FILE foo.txt DIR bar/ IF NOT ENDS_IN .txt OR STARTS_WITH f AND IS_FILE;";

        Filepath file = new Filepath("foo.txt");
        Directory dir = new Directory("bar/");

        EndsIn ends = new EndsIn(new Name(".txt"));
        NotCondition notEnds = new NotCondition(ends);
        StartsWith starts = new StartsWith(new Name("f"));
        IsFile isFile = new IsFile();
        AndCondition andCond = new AndCondition(starts, isFile);
        OrCondition orCond = new OrCondition(notEnds, andCond);

        Move move = new Move(file, dir, orCond);

        Program expectedAST = new Program(List.of(move));
        assertAST(expectedAST, input);
    }


    @Test
    void forLoopInDir() {
        String input = "FOR VAR file IN DIR foo/ DO " +
                "DELETE VAR file;" +
                "END;";

        Name file = new Name("file");
        Directory directory = new Directory("foo/");
        Delete delete = new Delete(file);
        For forLoop = new For(file, directory, List.of(delete));
        Program expectedAST = new Program(List.of(forLoop));

        assertAST(expectedAST, input);
    }

    @Test
    void forLoopInVar() {
        String input = "SET VAR foo DIR foo/;" +
                "FOR VAR file IN VAR foo DO " +
                "DELETE VAR file;" +
                "END;";

        Name foo = new Name("foo");
        Directory directory = new Directory("foo/");
        Set set = new Set(foo, directory);
        Name file = new Name("file");
        Delete delete = new Delete(file);
        For forLoop = new For(file, foo, List.of(delete));
        Program expectedAST = new Program(List.of(set, forLoop));

        assertAST(expectedAST, input);
    }

    @Test
    void forLoopComplex() {
        String input = "SET VAR foo DIR foo/;" +
                "FOR VAR file IN VAR foo DO " +
                "SET VAR pdfs DIR pdfs/;" +
                "SET VAR imgs DIR imgs/;" +
                "MOVE VAR file VAR pdfs IF ENDS_IN .pdf;" +
                "MOVE VAR file VAR imgs IF ENDS_IN .png;" +
                "DELETE VAR file;" +
                "END";

        Name foo = new Name("foo");
        Directory directory = new Directory("foo/");
        Set set = new Set(foo, directory);
        Name file = new Name("file");
        Name pdfs = new Name("pdfs");
        Set setPdfs = new Set(pdfs, new Directory("pdfs/"));
        Name imgs = new Name("imgs");
        Set setImgs = new Set(imgs, new Directory("imgs/"));
        Move movePdf = new Move(file, pdfs, new EndsIn(new Name(".pdf")));
        Move moveImg = new Move(file, imgs, new EndsIn(new Name(".png")));
        Delete delete = new Delete(file);
        For forLoop = new For(file, foo, List.of(setPdfs, setImgs, movePdf, moveImg, delete));
        Program expectedAST = new Program(List.of(set, forLoop));

        assertAST(expectedAST, input);
    }

    @Test
    void zipFile() {
        String input = "ZIP FILE report.txt DIR archive/;";

        Filepath file = new Filepath("report.txt");
        Directory archive = new Directory("archive/");
        Zip zip = new Zip(file, archive);
        Program expectedAST = new Program(List.of(zip));

        assertAST(expectedAST, input);
    }

    @Test
    void zipDir() {
        String input = "ZIP DIR project/ DIR archive/;";

        Directory project = new Directory("project/");
        Directory archive = new Directory("archive/");
        Zip zip = new Zip(project, archive);
        Program expectedAST = new Program(List.of(zip));

        assertAST(expectedAST, input);
    }

    @Test
    void zipVar() {
        String input = "SET VAR foo DIR project/;" +
                "ZIP VAR foo DIR archive/;";

        Name foo = new Name("foo");
        Directory project = new Directory("project/");
        Set set = new Set(foo, project);
        Directory archive = new Directory("archive/");
        Zip zip = new Zip(foo, archive);
        Program expectedAST = new Program(List.of(set, zip));

        assertAST(expectedAST, input);
    }

    @Test
    void zipIfEndsIn() {
        String input = "ZIP DIR project/ DIR archive/ IF ENDS_IN .txt;";

        Directory project = new Directory("project/");
        Directory archive = new Directory("archive/");
        EndsIn cond = new EndsIn(new Name(".txt"));
        Zip zip = new Zip(project, archive, cond);
        Program expectedAST = new Program(List.of(zip));

        assertAST(expectedAST, input);
    }

    @Test
    void unzipFile() {
        String input = "UNZIP FILE archive.zip DIR unpacked/;";

        Filepath archive = new Filepath("archive.zip");
        Directory unpacked = new Directory("unpacked/");
        Unzip unzip = new Unzip(archive, unpacked);
        Program expectedAST = new Program(List.of(unzip));

        assertAST(expectedAST, input);
    }

    @Test
    void unzipVar() {
        String input = "SET VAR foo FILE archive.zip;" +
                "UNZIP VAR foo DIR unpacked/;";

        Name foo = new Name("foo");
        Filepath archive = new Filepath("archive.zip");
        Set set = new Set(foo, archive);
        Directory unpacked = new Directory("unpacked/");
        Unzip unzip = new Unzip(foo, unpacked);
        Program expectedAST = new Program(List.of(set, unzip));

        assertAST(expectedAST, input);
    }

    @Test
    void unzipIfContains() {
        String input = "UNZIP FILE archive.zip DIR unpacked/ IF CONTAINS report;";

        Filepath archive = new Filepath("archive.zip");
        Directory unpacked = new Directory("unpacked/");
        Contains cond = new Contains(new Name("report"));
        Unzip unzip = new Unzip(archive, unpacked, cond);
        Program expectedAST = new Program(List.of(unzip));

        assertAST(expectedAST, input);
    }

    @Test
    void listDir() {
        String input = "LIST DIR foo/;";

        Directory foo = new Directory("foo/");
        ListFiles list = new ListFiles(foo);
        Program expectedAST = new Program(List.of(list));

        assertAST(expectedAST, input);
    }

    @Test
    void listVar() {
        String input = "SET VAR foo DIR foo/;" +
                "LIST VAR foo;";

        Name foo = new Name("foo");
        Directory fooDir = new Directory("foo/");
        Set set = new Set(foo, fooDir);
        ListFiles list = new ListFiles(foo);
        Program expectedAST = new Program(List.of(set, list));

        assertAST(expectedAST, input);
    }

    @Test
    void printVar() {
        String input = "SET VAR foo FILE foo.txt;" +
                "PRINT VAR foo;";

        Name foo = new Name("foo");
        Filepath file = new Filepath("foo.txt");
        Set set = new Set(foo, file);
        Print print = new Print(foo);
        Program expectedAST = new Program(List.of(set, print));

        assertAST(expectedAST, input);
    }

    @Test
    void mkdirDir() {
        String input = "MKDIR DIR new_folder/;";

        Directory dir = new Directory("new_folder/");
        Mkdir mkdir = new Mkdir(dir);
        Program expectedAST = new Program(List.of(mkdir));

        assertAST(expectedAST, input);
    }

    @Test
    void mkdirVar() {
        String input = "SET VAR folderName DIR back_up/;" +
                "MKDIR VAR folderName;";

        Name varName = new Name("folderName");
        Directory dir = new Directory("back_up/");
        Set set = new Set(varName, dir);

        Mkdir mkdir = new Mkdir(varName);
        Program expectedAST = new Program(List.of(set, mkdir));

        assertAST(expectedAST, input);
    }

    @Test
    void mkdirIfCondition() {
        // Test idempotency: Create directory only if it doesn't already exist
        String input = "MKDIR DIR logs/ IF NOT IS_DIRECTORY;";

        Directory dir = new Directory("logs/");
        IsDirectory isDir = new IsDirectory();
        NotCondition notCondition = new NotCondition(isDir);

        Mkdir mkdir = new Mkdir(dir, notCondition);
        Program expectedAST = new Program(List.of(mkdir));

        assertAST(expectedAST, input);
    }

    void assertAST(Program expectedAST, String input) {
        FileSystemLexer lexer = new FileSystemLexer(CharStreams.fromString(input));
        for (Token token : lexer.getAllTokens()) {
            System.out.println(token.getText());
        }
        lexer.reset();
        TokenStream tokens = new CommonTokenStream(lexer);
        FileSystemParser parser = new FileSystemParser(tokens);
        ParseTreeToAST visitor = new ParseTreeToAST();
        Program actualAST = visitor.visitProgram(parser.program());

        assertEquals(expectedAST, actualAST);
    }
}
