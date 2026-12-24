package net.sodm.util.value;

import net.sodm.util.type.ArrayType;
import net.sodm.util.type.Type;
import net.sodm.util.value.primitives.CharValue;
import net.sodm.util.value.primitives.NoneValue;
import net.sodm.util.value.primitives.StringValue;

import java.util.Arrays;
import java.util.Objects;

public class ArrayValue implements Value {
    private final ArrayType type;
    private final int size;
    protected final Value[] values;

    public ArrayValue(ArrayType arrayType, int size, Value defualtValue) {
        this.type = arrayType;
        this.size = size;
        this.values = new Value[size];
        Arrays.fill(values, defualtValue);
    }

    public ArrayValue(ArrayType arrayType, int size) {
        this(arrayType, size, NoneValue.INSTANCE);
    }

    protected ArrayValue(String s) {
        this.type = ArrayType.STR;
        this.size = s.length();
        this.values = s.chars().mapToObj(ch -> (char) ch).map(CharValue::new).toArray(Value[]::new);
    }

    public int size() {
        return size;
    }

    public Value[] getValues() {
        return values;
    }

    public void set(int index, Value value) {
        this.values[index] = value;
    }

    public Value get(int index) {
        return values[index];
    }

    public Type elementType() {
        return type.getElementType();
    }

    @Override
    public Type type() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ArrayValue that)) return false;
        return size == that.size && Objects.equals(type, that.type) && Objects.deepEquals(values, that.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, size, Arrays.hashCode(values));
    }

    @Override
    public String toString() {
        return type().typeName() + "@" + Integer.toHexString(hashCode());
    }
}
