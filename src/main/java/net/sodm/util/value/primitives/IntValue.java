package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

import java.util.Objects;

public class IntValue implements Value {
    private static final IntValue[] cache = new IntValue[256];

    static {
        for (int i = -128; i < 128; i++) {
            cache[i + 128] = new IntValue(i);
        }
    }

    private final long value;

    public static IntValue of(long i) {
        if (i < 128 && i >= -128)
            return cache[(int) (i + 128)];
        return new IntValue(i);
    }

    private IntValue(long value) {
        this.value = value;
    }

    public long get() {
        return value;
    }

    @Override
    public Type type() {
        return PrimitiveType.INT;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof IntValue intValue)) return false;
        return value == intValue.value;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
