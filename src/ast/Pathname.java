package ast;

import java.util.List;

public class Pathname extends Exp {
    private final List<Name> directories;

    public Pathname(List<Name> directories) {
        this.directories = directories;
    }

    public List<Name> getDirectories() {
        return directories;
    }

    @Override
    public <C,T> T accept(C context, TinyVarsVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public String toString() {
        return "TODO";
    }
}
