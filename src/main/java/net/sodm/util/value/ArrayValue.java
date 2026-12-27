package net.sodm.util.value;

import net.sodm.util.type.ArrayType;
import net.sodm.util.type.Noneable;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.primitives.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ArrayValue implements Value {
    private static final Map<Type, Value> DEFAULT_VALUES;

    static {
        DEFAULT_VALUES = new HashMap<>();
        DEFAULT_VALUES.put(PrimitiveType.INT, IntValue.of(0));
        DEFAULT_VALUES.put(PrimitiveType.FLOAT, new FloatValue(0));
        DEFAULT_VALUES.put(PrimitiveType.BOOL, BoolValue.FALSE);
        DEFAULT_VALUES.put(PrimitiveType.CHAR, new CharValue('\u0000'));
    }

    private final ArrayType type;
    private final int size;
    protected final Value[] values;

    public ArrayValue(ArrayType arrayType, int size, Value defaultValue) {
        this.type = arrayType;
        this.size = size;
        this.values = new Value[size];
        if (size != 0) {
            Arrays.fill(values, defaultValue);
        }
    }

    public ArrayValue(ArrayType arrayType, int size) {
        Value defaultValue;
        if (arrayType.getElementType() instanceof Noneable)
            defaultValue = NoneValue.INSTANCE;
        else if (arrayType.getElementType() instanceof ArrayType a)
            defaultValue = new ArrayValue(a, 0);
        else
            defaultValue = DEFAULT_VALUES.get(arrayType.getElementType());
        if (defaultValue == null)
            throw new RuntimeException("Cannot create array value with default null value type " + arrayType);
        this(arrayType, size, defaultValue);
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
        if (this.type == ArrayType.STR) {
            StringBuilder builder = new StringBuilder();
            for (Value v : values)
                builder.append(v);
            return builder.toString();
        }
        return Arrays.deepToString(values);
    }

    @Override
    public Value copy() {
        ArrayValue value = new ArrayValue(type, size);
        for (int i = 0; i < size; i++) {
            value.set(i, this.values[i].copy());
        }
        return value;
    }
}
