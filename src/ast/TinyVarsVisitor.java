package ast;

public interface TinyVarsVisitor<C,T> {
    // Recall: one visit method per concrete AST node subclass
    T visit(C context, Program p);
    T visit(C context, Name n);
    T visit(C context, Pathname pn);
    T visit(C context, Set s);
    T visit(C context, Move m);
    T visit(C context, EndsIn e);
    T visit(C context, StartsWith e);
    T visit(C context, Contains e);
}
