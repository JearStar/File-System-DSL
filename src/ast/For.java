package ast;

import java.util.List;

public class For extends Statement {
    private final Name item;
    private final Exp range;
    private final List<Statement> statements;

    public For(Name item, Exp range, List<Statement> statements) {
        this.item = item;
        this.range = range;
        this.statements = statements;
    }

    public Name getItem() {
        return item;
    }

    public Exp getRange() {
        return range;
    }

    public List<Statement> getStatements() {
        return statements;
    }

    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }
}
