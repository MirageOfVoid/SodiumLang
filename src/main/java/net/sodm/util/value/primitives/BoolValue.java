package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

import java.util.Objects;

public class BoolValue implements Value {
    public static final BoolValue TRUE = new BoolValue(true);
    public static final BoolValue FALSE = new BoolValue(false);

    private final boolean value;

    public static BoolValue of(boolean bl) {
        return bl ? TRUE : FALSE;
    }

    public boolean get() {
        return value;
    }

    private BoolValue(boolean value) {
        this.value = value;
    }

    @Override
    public Type type() {
        return PrimitiveType.BOOL;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BoolValue boolValue)) return false;
        return value == boolValue.value;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
