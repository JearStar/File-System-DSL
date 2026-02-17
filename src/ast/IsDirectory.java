package ast;

public class IsDirectory extends Condition{
    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }
    @Override
    public boolean equals(Object o) {
        return o instanceof IsDirectory;
    }
}
