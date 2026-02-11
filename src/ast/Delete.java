package ast;

import java.util.Objects;

public class Delete extends Statement {
    private final Exp exp;
    private final Condition cond;

    public Delete(Exp exp) {
        this.exp = exp;
        this.cond = null;
    }

    public Delete(Exp exp, Condition cond) {
        this.exp = exp;
        this.cond = cond;
    }

    public Exp getExp() {
        return exp;
    }

    public Condition getCond() {
        return cond;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Delete delete)) return false;
        return Objects.equals(getExp(), delete.getExp())
                && Objects.equals(getCond(), delete.getCond());
    }
}
