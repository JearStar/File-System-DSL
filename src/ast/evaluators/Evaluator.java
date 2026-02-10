package ast.evaluators;

import ast.*;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;


public class Evaluator implements FileManagementLangVisitor<StringBuilder,Integer> {
    // Map to store our current variable assignments
    // (note that we can only use names as keys here because we have implemented hashCode for them based on comparing the strings they contain!)
    private final Map<Name, Path> symbolTable = new HashMap<>();

    // mock path
    private final Path root;

    // For evaluating IF conditions against a filename
    private String conditionCandidate = null;

    public Evaluator(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }


    @Override
    public Integer visit(StringBuilder errors, Program p) {
        for (Statement s : p.getStatements()) {
            s.accept(errors, this);
            if (errors.length() > 0) {
                break;
            }
        }
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Name n) {
        if (!symbolTable.containsKey(n)) {
            errors.append("Undefined name: ")
                    .append(n)
                    .append("\n");
        }
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Filepath f) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Directory d) {
        // TODO
        return null;
    }


    @Override
    public Integer visit(StringBuilder errors, Set s) {
        Path value;

        if (s.getExp() instanceof Path p) {
            value = p;
        } else if (s.getExp() instanceof Name n) {
            value = symbolTable.get(n);
        } else {
            errors.append("Invalid expression in SET: ")
                    .append(s.getExp())
                    .append("\n");
            return null;
        }

        symbolTable.put(s.getName(), value);
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Move m) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Delete d) {
        // TODO
        return null;
    }


    @Override
    public Integer visit(StringBuilder errors, For f) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Contains c) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, StartsWith s) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, EndsIn e) {
        // TODO
        return null;
    }


    public Map<Name, Path> getSymbolTable() {
        return symbolTable;
    }
}
