package net.sodm.util.value.primitives;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

public class NumberValue implements Value {

    private static final NumberValue[] intCache = new NumberValue[256];

    static {
        for (int i = -128; i < 128; i++) {
            intCache[i + 128] = new NumberValue(i);
        }
    }

    public static NumberValue ofInt(int i) {
        if (i < 128 && i >= -128)
            return intCache[i + 128];
        return new NumberValue(i);
    }

    public static NumberValue ofFloat(float f) {
        return new NumberValue(f);
    }

    private final Number value;

    private NumberValue(int value) {
        this.value = value;
    }

    private NumberValue(float value) {
        this.value = value;
    }

    public Number getValue() {
        return value;
    }

    @Override
    public Type type() {
        return value instanceof Integer ? PrimitiveType.INT : PrimitiveType.FLOAT;
    }
}
