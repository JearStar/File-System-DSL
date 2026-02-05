package ast;

public class Delete extends Statement {
    private final Exp src;
    private final Exp dst;
    private final Condition cond;

    public Delete(Exp src, Exp dst) {
        this.src = src;
        this.dst = dst;
        this.cond = null;
    }

    public Delete(Exp src, Exp dst, Condition cond) {
        this.src = src;
        this.dst = dst;
        this.cond = cond;
    }

    public Exp getSrc() {
        return src;
    }

    public Exp getDst() {
        return dst;
    }

    public Condition getCond() {
        return cond;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }
}
