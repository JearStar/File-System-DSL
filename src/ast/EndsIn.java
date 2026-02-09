package ast;

public class EndsIn extends Condition {
    private final Name name;

    public EndsIn(Name name) {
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
