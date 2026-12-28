package net.sodm.util.type;

import java.util.HashMap;
import java.util.Map;

public class TupleType implements Iterable {
    private static final Map<Type, TupleType> MAP = new HashMap<>();

    private final Type elementType;

    public static TupleType of(Type elementType) {
        return MAP.computeIfAbsent(elementType, TupleType::new);
    }

    private TupleType(Type elementType) {
        this.elementType = elementType;
    }

    public Type getElementType() {
        return elementType;
    }

    @Override
    public String typeName() {
        return elementType.typeName() + "()";
    }

    @Override
    public String toString() {
        return "<" + typeName() + ">";
    }
}
