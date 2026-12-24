package net.sodm.util.type;

public class Noneable implements Type {
    private final Type inner;

    public Noneable(Type inner) {
        this.inner = inner;
    }

    public Type getInner() {
        return inner;
    }

    @Override
    public String typeName() {
        return inner.typeName() + "?";
    }

    @Override
    public String toString() {
        return "<" + typeName() + ">";
    }
}
