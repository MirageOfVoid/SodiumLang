package net.sodm.lib.function;

import net.sodm.util.type.Type;

public class FunctionParameter {
    private final String name;
    private final Type type;
    private final boolean constant;

    public FunctionParameter(String name, Type type, boolean constant) {
        this.name = name;
        this.type = type;
        this.constant = constant;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public boolean isConstant() {
        return constant;
    }
}
