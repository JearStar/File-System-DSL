package main;

import ast.Program;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.TokenStream;

import parser.FileSystemLexer;
import parser.FileSystemParser;

//import parser.ParseToASTVisitor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No input file given");
            return;
        }

        String fileName = args[0];
        StringBuilder source = new StringBuilder();
        try {
            List<String> lines = Files.readAllLines(Path.of(fileName));
            for (String line : lines) {
                source.append(line).append("\n");
            }
            System.out.println("File contents:\n" + source.toString());
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }

        try {
            // 2. Create lexer
            FileSystemLexer lexer =
                    new FileSystemLexer(CharStreams.fromString(source.toString()));

            // 3. Token stream
            TokenStream tokens = new CommonTokenStream(lexer);
//            CommonTokenStream tokens = new CommonTokenStream(lexer);
//            tokens.fill();
//
//            for (Token token : tokens.getTokens()) {
//                System.out.println(token.getText());
//            }
//
//
//
//            tokens.fill();
//
//            for (org.antlr.v4.runtime.Token token : tokens.getTokens()) {
//                System.out.println(token.getText());
//            }



            System.out.println("Done tokenizing");

            // 4. Parser
            FileSystemParser parser = new FileSystemParser(tokens);

//            // 5. Parse + build AST WE DON'T HAVE ANY OF THIS YET
//            ParseToASTVisitor visitor = new ParseToASTVisitor();
//            Program program =
//                    (Program) parser.program().accept(visitor);
//
//            System.out.println("Done parsing");
//
//            // 6. Execute / evaluate
//            program.evaluate();

            System.out.println("Done execution");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}

