package ast;

import java.util.Objects;

public class ListFiles extends Statement {
    private final Destination target;

    public ListFiles(Destination target) {
        this.target = target;
    }

    public Destination getTarget() {
        return target;
    }

    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ListFiles lf)) return false;
        return Objects.equals(getTarget(), lf.getTarget());
    }
}
