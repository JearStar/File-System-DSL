package ast;

public class Set extends Statement {
    private final Name name;
    private final String path;

    public Set(Name name, String path) {
        this.name = name;
        this.path = path;
    }

    public Name getName() {
        return name;
    }

    public String getPath() {
        return path;
    }


    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }
}
