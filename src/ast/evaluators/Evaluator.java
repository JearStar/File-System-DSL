package ast.evaluators;

import ast.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;


public class Evaluator implements FileManagementLangVisitor<EvalContext,String> {
    // Map to store our current variable assignments
    // (note that we can only use names as keys here because we have implemented hashCode for them based on comparing the strings they contain!)
    private final Map<Name, Filepath> fileTable = new HashMap<>();
    private final Map<Name, Directory> directoryTable = new HashMap<>();

    @Override
    public String visit(EvalContext context, Program p) {
        for (Statement s : p.getStatements()) {
            s.accept(context, this);
            if (!context.errors.isEmpty()) {
                break;
            }
        }
        return null;
    }

    @Override
    public String visit(EvalContext context, Name n) {
        if (fileTable.containsKey(n)) return fileTable.get(n).getPath();
        if (directoryTable.containsKey(n)) return directoryTable.get(n).getPath();
        context.errors.append("Undefined variable: ")
                .append(n)
                .append("\n");

        return null;
    }

    @Override
    public String visit(EvalContext context, Filepath f) {
        Path path = Paths.get(f.getPath());
        if (!Files.exists(path)) {
            context.errors.append("File does not exist: ").append(path).append("\n");
            return null;
        }
        if (!Files.isRegularFile(path)) {
            context.errors.append(path).append(" is not a file").append("\n");
            return null;
        }
        System.out.println("Valid file path: " + path);
        return f.getPath();
    }

    @Override
    public String visit(EvalContext context, Directory d) {
        Path path = Paths.get(d.getPath());
        if (!Files.exists(path)) {
            context.errors.append("Directory does not exist: ").append(path).append("\n");
            return null;
        }
        if (!Files.isDirectory(path)) {
            context.errors.append(path).append(" is not a directory").append("\n");
            return null;
        }
        System.out.println("Valid directory path: " + path);
        return d.getPath();
    }


    @Override
    public String visit(EvalContext context, Set s) {
        Object value;
        if (s.getExp() instanceof Filepath fp) {
            value = fp;
        }
        else if (s.getExp() instanceof Directory dir) {
            value = dir;
        }
        else if (s.getExp() instanceof Name n) {
            //Check if the variable name is in the fileTable or directoryTable
            value = fileTable.get(n);
            if (value == null) {
                value = directoryTable.get(n);
            }
            if (value == null) {
                context.errors.append("Tried setting variable to an undefined variable: ")
                        .append(n)
                        .append("\n");
                return null;
            }
        }
        else {
            context.errors.append("Invalid expression in SET: ")
                    .append(s.getExp())
                    .append("\n");
            return null;
        }

        Name target = s.getName();

        // Remove the variable from the tables, if they exist already
        fileTable.remove(target);
        directoryTable.remove(target);

        // Store value
        if (value instanceof Filepath fp) {
            fileTable.put(target, fp);
        }
        else {
            directoryTable.put(target, (Directory) value);
        }

        return null;
    }


    @Override
    public String visit(EvalContext context, Move m) {
        if (m.getSrc() == null) {
            context.errors.append("Src is null in move\n");
            return null;
        }
        if (m.getDst() == null) {
            context.errors.append("Dst is null in move\n");
            return null;
        }

        // Resolve source and destination
        String src = m.getSrc().accept(context, this);
        String dst = m.getDst().accept(context, this);

        if (src == null || dst == null) return null;

        // If there is a condition, evaluate it first
        if (m.getCond() != null) {
            context.conditionCandidate = src;

            String condResult = m.getCond().accept(context, this);

            context.conditionCandidate = null;

            // If condition failed (returned null), do not move
            if (condResult == null) return null;
        }

        // Perform move
        try {
            Files.move(
                    Path.of(src),
                    Path.of(dst).resolve(Path.of(src).getFileName())
            );
        } catch (IOException e) {
            context.errors
                    .append("Failed to move ")
                    .append(src)
                    .append(" to ")
                    .append(dst)
                    .append("\n");
        }

        return null;
    }


    @Override
    public String visit(EvalContext context, Delete d) {
        if (d.getExp() == null) {
            context.errors.append("Exp is null in delete\n");
            return null;
        }
        String exp = d.getExp().accept(context,this);

        if (exp == null) return null;

        if (d.getCond() == null) {
            try {
                boolean deleted = Files.deleteIfExists(Path.of(exp));
                if (!deleted) System.out.println("File does not exist");
                return null;
            } catch (IOException e) {
                context.errors.append("Failed to delete ").append(exp).append("\n");
            }
            return null;
        }

        context.conditionCandidate = exp;

        if (d.getCond().accept(context, this) == null) return null;

        try {
            boolean deleted = Files.deleteIfExists(Path.of(exp));
            if (!deleted) System.out.println("File does not exist");
            return null;
        } catch (IOException e) {
            context.errors.append("Failed to delete ").append(exp).append("\n");
        }
        return null;
    }


    @Override
    public String visit(EvalContext context, For f) {
        String targetPath = f.getRange().accept(context, this);
        if (targetPath == null) {
            context.errors.append("For loop target path invalid").append("\n");
            return null;
        }
        Filepath oldFilePath = null;
        Directory oldDirectory = null;

        if (fileTable.containsKey(f.getItem())) {
            oldFilePath = fileTable.get(f.getItem());
            fileTable.remove(f.getItem());
        }
        if (directoryTable.containsKey(f.getItem())) {
            oldDirectory = directoryTable.get(f.getItem());
            directoryTable.remove(f.getItem());
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Path.of(targetPath))) {
            for (Path p : stream) {
                Filepath currentFilePath = new Filepath(p.toString());
                Directory currentDirectory = new Directory(p.toString());
                fileTable.put(f.getItem(), currentFilePath);
                directoryTable.put(f.getItem(), currentDirectory);

                for (Statement statement : f.getStatements()) {
                    statement.accept(context, this);
                }
            }
        } catch (IOException e) {
            context.errors.append("Failed to iterate directory: ").append(targetPath).append("\n");
        }
        fileTable.remove(f.getItem());
        directoryTable.remove(f.getItem());

        if (oldFilePath != null) {
            fileTable.put(f.getItem(), oldFilePath);
        }

        if (oldDirectory != null) {
            directoryTable.put(f.getItem(), oldDirectory);
        }
        return null;
    }

    @Override
    public String visit(EvalContext context, Contains c) {
        if (context.conditionCandidate.contains(c.getName().getText())) return "pass";
        return null;
    }

    @Override
    public String visit(EvalContext context, StartsWith s) {
        Path path = Path.of(context.conditionCandidate);
        String fileName = path.getFileName().toString(); // just the filename
        if (fileName.startsWith(s.getName().getText())) return "pass";
        return null;
    }

    @Override
    public String visit(EvalContext context, EndsIn e) {
        Path path = Path.of(context.conditionCandidate);
        String fileName = path.getFileName().toString(); // only filename
        if (fileName.endsWith(e.getName().getText())) return "pass";
        return null;
    }

    public Map<Name, Directory> getDirectoryTable() {
        return directoryTable;
    }
    public Map<Name, Filepath> getFileTable() {
        return fileTable;
    }

}
