package ast;

import java.util.Objects;

public class Copy extends Statement {
    private final Exp src;
    private final Destination dst;
    private final Condition cond;

    public Copy(Exp src, Destination dst) {
        this.src = src;
        this.dst = dst;
        this.cond = null;
    }

    public Copy(Exp src, Destination dst, Condition cond) {
        this.src = src;
        this.dst = dst;
        this.cond = cond;
    }

    // Getters
    public Exp getSrc() {
        return src;
    }

    public Destination getDst() {
        return dst;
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
        if (!(o instanceof Copy copy)) return false;
        return Objects.equals(getSrc(), copy.getSrc())
                && Objects.equals(getDst(), copy.getDst())
                && Objects.equals(getCond(), copy.getCond());
    }
}
