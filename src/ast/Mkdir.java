package ast;

import java.util.Objects;

public class Mkdir extends Statement {
    private final Destination dst;
    private final Condition cond;

    public Mkdir(Destination dst) {
        this.dst = dst;
        this.cond = null;
    }

    public Mkdir(Destination dst, Condition cond) {
        this.dst = dst;
        this.cond = cond;
    }

    public Destination getDst() {
        return dst;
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
        if (!(o instanceof Mkdir mkdir)) return false;
        return Objects.equals(getDst(), mkdir.getDst())
                && Objects.equals(getCond(), mkdir.getCond());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDst(), getCond());
    }
}