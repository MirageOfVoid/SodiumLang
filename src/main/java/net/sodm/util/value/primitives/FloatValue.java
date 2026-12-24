package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

import java.util.Objects;

public class FloatValue implements Value {

    private final float value;

    public FloatValue(float value) {
        this.value = value;
    }

    public float get() {
        return value;
    }

    @Override
    public Type type() {
        return PrimitiveType.FLOAT;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FloatValue that)) return false;
        return Float.compare(value, that.value) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
