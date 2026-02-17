package ast;

public interface FileManagementLangVisitor<C,T> {
    // Recall: one visit method per concrete AST node subclass
    T visit(C context, Program p);
    T visit(C context, Name n);
    T visit(C context, Directory d);
    T visit(C context, Filepath f);
    T visit(C context, Set s);
    T visit(C context, Move m);
    T visit(C context, Delete d);
    T visit(C context, For f);
    T visit(C context, EndsIn e);
    T visit(C context, StartsWith e);
    T visit(C context, Contains e);
    T visit(C context, Size s);
    T visit(C context, IsFile i);
    T visit(C context, IsDirectory i);
    T visit(C context, OrCondition o);
    T visit(C context, AndCondition a);
    T visit(C context, NotCondition n);
    T visit(C context, Copy c);
    T visit(C context, Zip z);
    T visit(C context, Unzip u);
    T visit(C context, ListFiles l);
    T visit(C context, Print p);
    T visit(C context, Mkdir m);
}
