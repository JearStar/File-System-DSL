package ast;

public class OrCondition extends Condition {
    private final Condition left;
    private final Condition right;

    public OrCondition(Condition left, Condition right) {
        this.left = left;
        this.right = right;
    }

    public Condition getLeft() { return left; }
    public Condition getRight() { return right; }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof OrCondition c)) return false;
        return left.equals(c.left) && right.equals(c.right);
    }
}
