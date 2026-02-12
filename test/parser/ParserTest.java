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
    void happyDirPath() {
        String input = "SET VAR foo DIR /bar/;";

        Set set = new Set(new Name("foo"), new Directory("/bar/"));
        Program expectedAST = new Program(List.of(set));

        assertAST(expectedAST, input);
    }

    @Test
    void happyFilePath() {
        String input = "SET VAR foo FILE /bar/file.txt;";

        Set set = new Set(new Name("foo"), new Filepath("/bar/file.txt"));
        Program expectedAST = new Program(List.of(set));

        assertAST(expectedAST, input);
    }

    @Test
    void happyVar() {
        String input = "SET VAR foo FILE file.txt; \nSET VAR bar VAR foo;";

        Set setFoo = new Set(new Name("foo"), new Filepath("file.txt"));
        Set setBar = new Set(new Name("bar"), new Name("foo"));
        Program expectedAST = new Program(List.of(setFoo, setBar));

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
