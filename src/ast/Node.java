package ast;

public abstract class Node {
    abstract public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v); // so that we remember to define this in all subclasses
}
