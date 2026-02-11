package ast;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EndsIn endsIn)) return false;
        return Objects.equals(getName(), endsIn.getName());
    }
}
