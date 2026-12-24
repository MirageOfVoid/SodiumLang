package net.sodm.util.type;

import java.util.HashMap;
import java.util.Map;

public class ArrayType implements Type {
    private final Type elementType;

    private static final Map<Type, ArrayType> ARRAY_TYPES = new HashMap<>();

    public static ArrayType of(Type elementType) {
        return ARRAY_TYPES.computeIfAbsent(elementType, ArrayType::new);
    }

    public static final ArrayType STR = of(PrimitiveType.CHAR);

    private ArrayType(Type elementType) {
        this.elementType = elementType;
    }

    public Type getElementType() {
        return elementType;
    }

    @Override
    public String toString() {
        return "<" + typeName() + ">";
    }

    @Override
    public String typeName() {
        return elementType.typeName() + "[]";
    }
}
