package ast;

public class Set extends Statement {
    private final Name name;
    private final Pathname path;

    public Set(Name name, Pathname path) {
        this.name = name;
        this.path = path;
    }

    public Name getName() {
        return name;
    }

    public Pathname getPath() {
        return path;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLang<C,T> v) {
        return v.visit(context, this);
    }
}
