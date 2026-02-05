package ast;

public class Contains extends Condition {
    private final Name name;

    public Contains(Name name) {
        this.name = name;
    }

    public Name getName() {
        return name;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }
}
