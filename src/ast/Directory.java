package ast;

import java.util.Objects;

public class Directory extends Destination {
    private final String path;

    public Directory(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }

    @Override
    public <C,T> T accept(C context, FileManagementLangVisitor<C,T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Directory directory)) return false;
        return Objects.equals(getPath(), directory.getPath());
    }
}
