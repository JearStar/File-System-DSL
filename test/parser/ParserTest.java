package parser;

import ast.Program;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.TokenStream;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    void assertAST(Program expectedAST, String input) {
        FileSystemLexer lexer = new FileSystemLexer(CharStreams.fromString(input));
        TokenStream tokens = new CommonTokenStream(lexer);
        FileSystemParser parser = new FileSystemParser(tokens);
        ParseTreeToAST visitor = new ParseTreeToAST();
        Program actualAST = visitor.visitProgram(parser.program());

        assertEquals(expectedAST, actualAST);
    }
}
