package ast;

import java.util.List;

public class Directory extends Destination {
    private final List<Name> segments;

    public Directory(List<Name> segments) {
        this.segments = segments;
    }

    public List<Name> getSegments() {
        return segments;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public String toString() {
        return "TODO";
    }
}
