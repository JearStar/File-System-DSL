package ast;

import java.util.Objects;

public class Print extends Statement {
    private final Exp name;
    private final Condition cond;

    public Print(Name name) {
        this.name = name;
        this.cond = null;
    }
    public Print(Name name, Condition cond) {
        this.name = name;
        this.cond = cond;
    }

    public Exp getName() {
        return name;
    }

    public Condition getCond() {
        return cond;
    }

    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Print p)) return false;
        return Objects.equals(getName(), p.getName());
    }
}
