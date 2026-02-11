package ast;

import java.util.Objects;

public class Move extends Statement {
    private final Exp src;
    private final Destination dst;
    private final Condition cond;

    public Move(Exp src, Destination dst) {
        this.src = src;
        this.dst = dst;
        this.cond = null;
    }

    public Move(Exp src, Destination dst, Condition cond) {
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
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Move move)) return false;
        return Objects.equals(getSrc(), move.getSrc())
                && Objects.equals(getDst(), move.getDst())
                && Objects.equals(getCond(), move.getCond());
    }
}
