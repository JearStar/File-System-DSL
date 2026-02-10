package ast;

public class Set extends Statement {
    private final Name name;
    private final Filepath path;

    public Set(Name name, Filepath path) {
        this.name = name;
        this.path = path;
    }

    public Name getName() {
        return name;
    }

    public Filepath getPath() {
        return path;
    }


    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }
}
