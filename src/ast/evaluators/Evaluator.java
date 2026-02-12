package ast.evaluators;

import ast.*;

import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;


public class Evaluator implements FileManagementLangVisitor<StringBuilder,Boolean> {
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
    public Boolean visit(StringBuilder errors, Program p) {
        for (Statement s : p.getStatements()) {
            s.accept(errors, this);
            if (errors.length() > 0) {
                break;
            }
        }
        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, Name n) {
        if (!symbolTable.containsKey(n)) {
            errors.append("Undefined name: ")
                    .append(n)
                    .append("\n");
        }
        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, Filepath f) {
        Path path = Paths.get(f.getPath());
        if (Files.exists(path) && Files.isRegularFile(path)) {
            System.out.println("Valid file path: " + path);
            return true;
        } else {
            errors.append("Invalid file path: ").append(path).append("\n");
            return false;
        }
    }

    @Override
    public Boolean visit(StringBuilder errors, Directory d) {
        Path path = Paths.get(d.getPath());
        if (Files.exists(path) && Files.isDirectory(path)) {
            System.out.println("Valid directory path: " + path);
            return true;
        } else {
            errors.append("Invalid directory path: ").append(path).append("\n");
            return false;
        }
    }


    @Override
    public Boolean visit(StringBuilder errors, Set s) {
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
    public Boolean visit(StringBuilder errors, Move m) {
        if (m.getSrc() == null) {
            errors.append("Src is null in move\n");
            return false;
        }
        if (m.getDst() == null) {
            errors.append("Dst is null in move\n");
            return false;
        }
        // check src and dst
        if (!m.getSrc().accept(errors, this)) return false;
        if (!m.getDst().accept(errors, this)) return false;

        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, Delete d) {
        // TODO
        return null;
    }


    @Override
    public Boolean visit(StringBuilder errors, For f) {
        // TODO
        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, Contains c) {

        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, StartsWith s) {
        // TODO
        return null;
    }

    @Override
    public Boolean visit(StringBuilder errors, EndsIn e) {
        // TODO
        return null;
    }


    public Map<Name, Path> getSymbolTable() {
        return symbolTable;
    }
}
