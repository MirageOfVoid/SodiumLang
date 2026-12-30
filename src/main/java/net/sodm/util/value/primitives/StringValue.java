package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.IterableValue;
import net.sodm.util.value.Value;

public class StringValue implements IterableValue {
    private final String str;

    public StringValue(String value) {
        this.str = value;
    }

    @Override
    public Type type() {
        return PrimitiveType.STR;
    }

    @Override
    public String toString() {
        return str;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof StringValue that)) return false;
        return this.str.equals(that.str);
    }

    @Override
    public int hashCode() {
        return str.hashCode();
    }

    @Override
    public int size() {
        return str.length();
    }

    @Override
    public Value get(int index) {
        return new CharValue(str.charAt(index));
    }
}
