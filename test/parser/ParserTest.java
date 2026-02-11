package parser;

import ast.*;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.TokenStream;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {
    @Test
    void happyPath() {
        String input = "SET foo /;";

        Set set = new Set(new Name("foo"), new Directory(List.of()));
        Program expectedAST = new Program(List.of(set));

        assertAST(expectedAST, input);
    }

    void assertAST(Program expectedAST, String input) {
        FileSystemLexer lexer = new FileSystemLexer(CharStreams.fromString(input));
        TokenStream tokens = new CommonTokenStream(lexer);
        FileSystemParser parser = new FileSystemParser(tokens);
        ParseTreeToAST visitor = new ParseTreeToAST();
        Program actualAST = visitor.visitProgram(parser.program());

        assertEquals(expectedAST, actualAST);
    }
}
