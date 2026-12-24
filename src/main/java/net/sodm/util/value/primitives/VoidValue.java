package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

public class VoidValue implements Value {
    public static final VoidValue INSTANCE = new VoidValue();

    private VoidValue() {}

    @Override
    public Type type() {
        return PrimitiveType.VOID;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof VoidValue;
    }
}
