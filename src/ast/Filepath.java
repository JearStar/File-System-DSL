package ast;

import java.util.Objects;

public class Filepath extends Destination {
    private final String path;

    public Filepath(String path) {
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
        if (!(o instanceof Filepath directory)) return false;
        return Objects.equals(getPath(), directory.getPath());
    }
}
