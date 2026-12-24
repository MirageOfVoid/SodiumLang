package net.sodm.util.value.primitives;

import net.sodm.util.type.ArrayType;
import net.sodm.util.type.Type;
import net.sodm.util.value.ArrayValue;
import net.sodm.util.value.Value;

import java.util.Arrays;
import java.util.Objects;

public class StringValue extends ArrayValue {
    public StringValue(String value) {
        super(value);
    }

    @Override
    public Type type() {
        return ArrayType.STR;
    }

    private StringBuilder cache = null;
    private boolean changed = false;

    @Override
    public String toString() {
        if (cache == null) {
            cache = new StringBuilder();
            changed = true;
        }
        if (changed) {
            changed = false;
            cache = new StringBuilder();
            for (Value value : values) {
                cache.append(value);
            }
        }
        return cache.toString();
    }

    @Override
    public Value get(int index) {
        return super.get(index);
    }

    @Override
    public void set(int index, Value value) {
        this.changed = true;
        super.set(index, value);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ArrayValue that)) return false;
        return Arrays.equals(super.values, that.getValues());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(values);
    }
}
