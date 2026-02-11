package ast;

import java.util.List;
import java.util.Objects;

public class Filepath extends Exp {
    private final List<Name> segments;
    private final Name filename;

    public Filepath(List<Name> segments, Name filename) {
        this.segments = segments;
        this.filename = filename;
    }

    public List<Name> getSegments() {
        return segments;
    }

    public Name getFilename() {
        return filename;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Filepath filepath)) return false;
        return Objects.equals(getSegments(), filepath.getSegments())
                && Objects.equals(getFilename(), filepath.getFilename());
    }
}
