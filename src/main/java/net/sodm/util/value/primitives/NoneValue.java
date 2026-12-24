package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

public class NoneValue implements Value {
    public static final NoneValue INSTANCE = new NoneValue();

    private NoneValue() {}

    @Override
    public Type type() {
        return PrimitiveType.NONE;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof NoneValue;
    }

    @Override
    public String toString() {
        return "none";
    }
}
