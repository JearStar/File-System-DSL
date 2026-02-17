package ast.evaluators;

import ast.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;


public class Evaluator implements FileManagementLangVisitor<EvalContext,String> {
    // Map to store our current variable assignments
    // (note that we can only use names as keys here because we have implemented hashCode for them based on comparing the strings they contain!)
    private final Map<Name, Filepath> fileTable = new HashMap<>();
    private final Map<Name, Directory> directoryTable = new HashMap<>();

    @Override
    public String visit(EvalContext context, Program p) {
        for (Statement s : p.getStatements()) {
            s.accept(context, this);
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
        // Only error if it's actually a directory (collision)
        if (Files.exists(path) && Files.isDirectory(path)) {
            context.errors.append(path).append(" is a directory, but a file was expected\n");
            return null;
        }
        return f.getPath();
    }

//    @Override
//    public String visit(EvalContext context, Directory d) {
//        Path path = Paths.get(d.getPath());
//        if (!Files.exists(path)) {
//            context.errors.append("Directory does not exist: ").append(path).append("\n");
//            return null;
//        }
//        if (!Files.isDirectory(path)) {
//            context.errors.append(path).append(" is not a directory").append("\n");
//            return null;
//        }
//        System.out.println("Valid directory path: " + path);
//        return d.getPath();
//    }
    @Override
    public String visit(EvalContext context, Directory d) {
        // We stop checking for existence here.
        // We just return the path so the command can decide what to do with it.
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
    public String visit(EvalContext context, Copy c) {
        if (c.getSrc() == null) {
            context.errors.append("Src is null in copy\n");
            return null;
        }
        if (c.getDst() == null) {
            context.errors.append("Dst is null in copy\n");
            return null;
        }

        // Resolve source and destination
        String src = c.getSrc().accept(context, this);
        String dst = c.getDst().accept(context, this);

        if (src == null || dst == null || src.equals(dst)) return null;

        if (!Files.exists(Path.of(src))) {
            context.errors.append("Source does not exist: ").append(src).append("\n");
            return null;
        }

        // Evaluate condition if present
        if (c.getCond() != null) {
            context.conditionCandidate = src;
            String condResult = c.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null;
        }

        try {
            copyRecursive(Path.of(src), Path.of(dst).resolve(Path.of(src).getFileName()));
        } catch (IOException e) {
            context.errors.append("Failed to copy ")
                    .append(src)
                    .append(" to ")
                    .append(dst)
                    .append("\n");
        }

        return null;
    }

    @Override
    public String visit(EvalContext context, Mkdir m) {
        // 1. Get the path string (e.g., "new_folder")
        String dstPath = m.getDst().accept(context, this);
        if (dstPath == null) return null; // Variable undefined error

        Path path = Paths.get(dstPath);

        // 2. Evaluate the optional IF condition
        if (m.getCond() != null) {
            context.conditionCandidate = dstPath;
            String condResult = m.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null;
        }

        // 3. Execution Logic
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("Created directory: " + dstPath);
            } else if (!Files.isDirectory(path)) {
                context.errors.append("Path exists but is a file: ").append(dstPath).append("\n");
            }
        } catch (IOException e) {
            context.errors.append("IO Error creating directory: ").append(dstPath).append("\n");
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

        if (src == null || dst == null || src.equals(dst)) return null;

        if (!Files.exists(Path.of(src))) {
            context.errors.append("Source does not exist: ").append(src).append("\n");
            return null;
        }

        // If there is a condition, evaluate it first
        if (m.getCond() != null) {
            context.conditionCandidate = src;
            String condResult = m.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null;
        }

        try {
            moveRecursive(Path.of(src), Path.of(dst));
        } catch (IOException e) {
            context.errors.append("Failed to move ")
                    .append(src)
                    .append(" to ")
                    .append(dst)
                    .append("\n");
        }

        return null;
    }

// --- Helper Methods ---

    private void copyRecursive(Path src, Path dst) throws IOException {
        if (Files.isDirectory(src)) {
            if (!Files.exists(dst)) Files.createDirectories(dst);
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(src)) {
                for (Path entry : stream) {
                    copyRecursive(entry, dst.resolve(entry.getFileName()));
                }
            }
        } else {
            Path targetPath = dst;
            int counter = 1;
            while (Files.exists(targetPath)) {
                String fileName = src.getFileName().toString();
                int dotIndex = fileName.lastIndexOf('.');
                String name = dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
                String ext = dotIndex > 0 ? fileName.substring(dotIndex) : "";
                targetPath = dst.getParent().resolve(name + "_" + counter + ext);
                counter++;
            }
            Files.copy(src, targetPath);
        }
    }

    private void moveRecursive(Path src, Path dst) throws IOException {
        Path targetPath = dst.resolve(src.getFileName());
        if (Files.exists(targetPath)) {
            int counter = 1;
            String baseName = src.getFileName().toString();
            while (Files.exists(targetPath)) {
                targetPath = dst.resolve(baseName + "_" + counter);
                counter++;
            }
        }

        Files.move(src, targetPath);
    }


    private long computeSize(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (var stream = Files.walk(path)) {
                return stream.filter(Files::isRegularFile)
                        .mapToLong(p -> {
                            try { return Files.size(p); }
                            catch (IOException e) { return 0; }
                        })
                        .sum();
            }
        } else {
            return Files.size(path);
        }
    }



    @Override
    public String visit(EvalContext context, Delete d) {
        if (d.getExp() == null) {
            context.errors.append("Exp is null in delete\n");
            return null;
        }
        String exp = d.getExp().accept(context,this);

        if (exp == null) return null;

        if (d.getCond() != null) {
            context.conditionCandidate = exp;
            if (d.getCond().accept(context, this) == null) return null;
        }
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
    public String visit(EvalContext context, ListFiles list) {
        if (list.getTarget() == null) {
            context.errors.append("LIST target is null\n");
            return null;
        }

        String targetPath = list.getTarget().accept(context, this);
        if (targetPath == null) return null;

        Path dir = Path.of(targetPath);
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            context.errors.append(targetPath).append(" is not a directory\n");
            return null;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            System.out.println("Listing contents of: " + dir);

            for (Path entry : stream) {
                boolean isDir = Files.isDirectory(entry);

                long size = computeSize(entry);

                String name = entry.getFileName().toString();
                if (isDir) {
                    name += "/"; // add slash for directories
                }

                System.out.println(" - " + name + " (" + size + " bytes)");
            }

        } catch (IOException e) {
            context.errors.append("Failed to list directory: ")
                    .append(targetPath)
                    .append("\n");
        }

        return null;
    }


    @Override
    public String visit(EvalContext context, Print print) {
        if (print.getName() == null) {
            context.errors.append("PRINT expression is null\n");
            return null;
        }

        String value = print.getName().accept(context, this);
        if (print.getCond() != null) {
            context.conditionCandidate = value;
            String condResult = print.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null; // condition failed
        }
        if (value == null) {
            System.out.println("PRINT " + print.getName() + " has not been set\n");
            return null;
        }

        System.out.println("PRINT " + value);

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

                for (Statement statement : f.getStatements()) statement.accept(context, this);
            }
        } catch (IOException e) {
            context.errors.append("Failed to iterate directory: ").append(targetPath).append("\n");
        }

        fileTable.remove(f.getItem());
        directoryTable.remove(f.getItem());

        if (oldFilePath != null) fileTable.put(f.getItem(), oldFilePath);
        if (oldDirectory != null) directoryTable.put(f.getItem(), oldDirectory);

        return null;
    }

    @Override
    public String visit(EvalContext context, Zip z) {
        if (z.getSrc() == null || z.getDst() == null) return null;

        String srcPath = z.getSrc().accept(context, this);
        String dstPath = z.getDst().accept(context, this);

        if (srcPath == null || dstPath == null) return null;

        if (!Files.exists(Path.of(srcPath)) || !Files.isDirectory(Path.of(srcPath))) {
            context.errors.append("ZIP source directory does not exist: ").append(srcPath).append("\n");
            return null;
        }

        // Evaluate condition first
        if (z.getCond() != null) {
            context.conditionCandidate = srcPath;
            String condResult = z.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null; // condition failed
        }

        Path src = Path.of(srcPath);
        Path dst = Path.of(dstPath).resolve(src.getFileName().toString() + ".zip");

        // Only allow directories to be zipped
        if (!Files.isDirectory(src)) return null;

        try {
            zipDirectory(src, dst);
        } catch (IOException e) {
            context.errors.append("Failed to zip directory ").append(srcPath)
                    .append(" to ").append(dstPath).append("\n");
        }

        return null;
    }

    @Override
    public String visit(EvalContext context, Unzip u) {
        if (u.getSrc() == null || u.getDst() == null) return null;

        String srcPath = u.getSrc().accept(context, this);
        String dstPath = u.getDst().accept(context, this);

        if (srcPath == null || dstPath == null) return null;

        if (!Files.exists(Path.of(dstPath)) || !Files.isDirectory(Path.of(dstPath))) {
            context.errors.append("Unzip destination directory does not exist: ").append(srcPath).append("\n");
            return null;
        }

        // Evaluate condition first
        if (u.getCond() != null) {
            context.conditionCandidate = srcPath;
            String condResult = u.getCond().accept(context, this);
            context.conditionCandidate = null;
            if (condResult == null) return null; // condition failed
        }

        Path src = Path.of(srcPath);
        Path dst = Path.of(dstPath);

        if (!Files.exists(Path.of(srcPath))) {
            context.errors.append("File to UNZIP does not exist: ").append(srcPath).append("\n");
            return null;
        }

        // Only allow .zip files to be unzipped
        if (!Files.isRegularFile(src) || !srcPath.toLowerCase().endsWith(".zip")) return null;

        try {
            unzipFile(src, dst);
        } catch (IOException e) {
            context.errors.append("Failed to unzip file ").append(srcPath)
                    .append(" to ").append(dstPath).append("\n");
        }

        return null;
    }

    private void zipDirectory(Path folder, Path dst) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(dst))) {
            Files.walk(folder)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        ZipEntry entry = new ZipEntry(folder.relativize(path).toString());
                        try {
                            zos.putNextEntry(entry);
                            Files.copy(path, zos);
                            zos.closeEntry();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }

    private void unzipFile(Path src, Path dst) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(src))) {
            ZipEntry entry;

            // Determine root folder name from the zip file itself
            String zipRoot = src.getFileName().toString();
            if (zipRoot.endsWith(".zip")) zipRoot = zipRoot.substring(0, zipRoot.length() - 4);

            Path rootFolderPath = dst.resolve(zipRoot);
            Files.createDirectories(rootFolderPath); // ensure the root folder exists

            while ((entry = zis.getNextEntry()) != null) {
                Path outPath = rootFolderPath.resolve(entry.getName());

                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Files.createDirectories(outPath.getParent());
                    Files.copy(zis, outPath, StandardCopyOption.REPLACE_EXISTING);
                }

                zis.closeEntry();
            }
        }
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

    @Override
    public String visit(EvalContext context, IsFile isFile) {
        Path path = Path.of(context.conditionCandidate);
        if (Files.exists(path) && Files.isRegularFile(path)) {
            return "pass";
        }
        return null;
    }

    @Override
    public String visit(EvalContext context, IsDirectory isDirectory) {
        Path path = Path.of(context.conditionCandidate);
        if (Files.exists(path) && Files.isDirectory(path)) {
            return "pass";
        }
        return null;
    }


    @Override
    public String visit(EvalContext context, Size s) {
        Path path = Path.of(context.conditionCandidate);
        if (!Files.exists(path)) return null;

        try {
            long fileSize = computeSize(path);

            boolean pass = switch (s.getComparator()) {
                case LT -> fileSize < s.getSizeInBytes();
                case LE -> fileSize <= s.getSizeInBytes();
                case GT -> fileSize > s.getSizeInBytes();
                case GE -> fileSize >= s.getSizeInBytes();
                case EQ -> fileSize == s.getSizeInBytes();
                case NEQ -> fileSize != s.getSizeInBytes();
            };

            if (pass) return "pass";

        } catch (IOException e) {
            context.errors.append("Failed to get size of ").append(path).append("\n");
        }

        return null; // condition failed
    }
    @Override
    public String visit(EvalContext context, OrCondition orCond) {
        // short-circuit OR
        String left = orCond.getLeft().accept(context, this);
        if (left != null) return "pass";  // left passed
        String right = orCond.getRight().accept(context, this);
        if (right != null) return "pass"; // right passed
        return null; // both failed
    }

    @Override
    public String visit(EvalContext context, AndCondition andCond) {
        // short-circuit AND
        String left = andCond.getLeft().accept(context, this);
        if (left == null) return null;  // left failed, AND fails
        String right = andCond.getRight().accept(context, this);
        return right; // null if right fails, "pass" if right passes
    }

    @Override
    public String visit(EvalContext context, NotCondition notCond) {
        String result = notCond.getInner().accept(context, this);
        return result == null ? "pass" : null; // invert
    }


    public Map<Name, Directory> getDirectoryTable() {
        return directoryTable;
    }
    public Map<Name, Filepath> getFileTable() {
        return fileTable;
    }

}
