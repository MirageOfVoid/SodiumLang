package net.sodm.lib.function;

import net.sodm.util.type.Type;

public class FunctionParameter {
    private final String name;
    private final Type type;
    private final boolean noneable;
    private final boolean constant;

    public FunctionParameter(String name, Type type, boolean noneable, boolean constant) {
        this.name = name;
        this.type = type;
        this.noneable = noneable;
        this.constant = constant;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public boolean isNoneable() {
        return noneable;
    }

    public boolean isConstant() {
        return constant;
    }
}
