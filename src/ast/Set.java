package ast;

import java.util.Objects;

public class Set extends Statement {
    private final Name name;
    private final Exp exp;

    public Set(Name name, Exp exp) {
        this.name = name;
        this.exp = exp;
    }

    public Name getName() {
        return name;
    }

    public Exp getExp() {
        return exp;
    }


    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Set set)) return false;
        return Objects.equals(getName(), set.getName())
                && Objects.equals(getExp(), set.getExp());
    }
}
