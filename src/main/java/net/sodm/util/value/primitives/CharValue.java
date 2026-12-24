package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

import java.util.Objects;

public class CharValue implements Value {
    public static final CharValue DEFAULT = new CharValue('\u0000');

    private final char value;

    public CharValue(char value) {
        this.value = value;
    }

    public char get() {
        return value;
    }

    @Override
    public Type type() {
        return PrimitiveType.CHAR;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CharValue charValue)) return false;
        return value == charValue.value;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
