package ast;

import java.util.Objects;

public class Size extends Condition {
    private final Comparator comparator;
    private final int sizeInBytes;

    public enum Comparator {
        LT, GT, LE, GE, EQ, NEQ
    }

    public Size(Comparator comparator, int sizeInBytes) {
        this.comparator = comparator;
        this.sizeInBytes = sizeInBytes;
    }

    public Comparator getComparator() {
        return comparator;
    }

    public int getSizeInBytes() {
        return sizeInBytes;
    }

    @Override
    public <C, T> T accept(C context, FileManagementLangVisitor<C, T> v) {
        return v.visit(context, this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Size size)) return false;
        return sizeInBytes == size.sizeInBytes && comparator == size.comparator;
    }

    @Override
    public int hashCode() {
        return Objects.hash(comparator, sizeInBytes);
    }
}
