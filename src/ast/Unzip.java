package ast;

import java.util.Objects;

public class Unzip extends Statement {
    private final Exp src;
    private final Destination dst;
    private final Condition cond;

    public Unzip(Exp src, Destination dst) {
        this.src = src;
        this.dst = dst;
        this.cond = null;
    }

    public Unzip(Exp src, Destination dst, Condition cond) {
        this.src = src;
        this.dst = dst;
        this.cond = cond;
    }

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
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Unzip unzip)) return false;
        return Objects.equals(getSrc(), unzip.getSrc())
                && Objects.equals(getDst(), unzip.getDst())
                && Objects.equals(getCond(), unzip.getCond());
    }
}
