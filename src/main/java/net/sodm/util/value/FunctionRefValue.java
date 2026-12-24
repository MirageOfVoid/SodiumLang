package net.sodm.util.value;

import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;

public class FunctionRefValue implements Value {
    private final String name;

    public FunctionRefValue(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public Type type() {
        return PrimitiveType.FUNCTION_REF;
    }
}
