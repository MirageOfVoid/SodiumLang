package net.sodm.util.value;

import net.sodm.util.type.TupleType;
import net.sodm.util.type.Type;

import java.util.Arrays;
import java.util.Objects;

public class TupleValue implements IterableValue {

    private final TupleType tupleType;
    private final Value[] values;

    public TupleValue(TupleType tupleType, Value[] values) {
        this.tupleType = tupleType;
        this.values = values;
    }

    @Override
    public int size() {
        return values.length;
    }

    public Value get(int index) {
        return values[index];
    }

    @Override
    public Type type() {
        return tupleType;
    }

    @Override
    public String toString() {
        return tupleType.typeName() + "@" + Integer.toHexString(hashCode());
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof TupleValue that)) return false;
        return Objects.equals(tupleType, that.tupleType) && Objects.deepEquals(values, that.values);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tupleType, Arrays.hashCode(values));
    }
}
