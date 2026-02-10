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
    public Object visit(StringBuilder errors, Program p) {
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
        // TODO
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
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Move m) {
        // TODO
        return null;
    }

    @Override
    public Integer visit(StringBuilder errors, Delete d) {
        // 1) Evaluate src and dst to Paths
        Path srcPath = evalExpToPath(errors, d.getSrc());
        if (srcPath == null) return -1;

        Path dstPath = null;
        if (d.getDst() != null) {
            dstPath = evalExpToPath(errors, d.getDst());
            if (dstPath == null) return -1;
        }

        // 2) Choose deletion target(s)
        // If dst is used as a directory scope, interpret delete as deleting src within dst
        // Otherwise delete src directly.
        Path target = (dstPath == null) ? srcPath : resolveWithin(dstPath, srcPath.getFileName());

        if (target == null) {
            errors.append("DELETE error: could not resolve target.\n");
            return -1;
        }

        // 3) Enforce sandbox + safety
        Path safeTarget = normalizeAndCheckUnderRoot(errors, target);
        if (safeTarget == null) return -1;

        // Disallow deleting the sandbox root itself
        if (safeTarget.equals(root)) {
            errors.append("DELETE refused: cannot delete the sandbox root: ").append(root).append("\n");
            return -1;
        }

        // 4) Apply IF condition (if any) on basename
        String basename = safeTarget.getFileName() == null ? safeTarget.toString() : safeTarget.getFileName().toString();
        if (!ifPasses(errors, d.getCond(), basename)) {
            return 0; // condition failed => no-op
        }

        // 5) Perform deletion (recursive for directories)
        try {
            if (!Files.exists(safeTarget)) {
                // Decide whether that's an error or a no-op; here: no-op
                return 0;
            }
            deleteRecursivelyIfDirectory(safeTarget);

            // Optional: if src is a Name variable, and it mapped to this path, remove it
            if (d.getSrc() instanceof Name n) {
                Path bound = symbolTable.get(n);
                if (bound != null && bound.toAbsolutePath().normalize().equals(safeTarget)) {
                    symbolTable.remove(n);
                }
            }

            return 0;
        } catch (IOException e) {
            errors.append("DELETE failed for ").append(safeTarget).append(": ").append(e.getMessage()).append("\n");
            return -1;
        }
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


    public Map<Name, Integer> getSymbolTable() {
        return symbolTable;
    }
}
