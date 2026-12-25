package net.sodm.lib.function;

import net.sodm.util.type.TypeId;

public class FunctionParameterHeader {
    private final String name;
    private final TypeId type;
    private final boolean constant;

    public FunctionParameterHeader(String name, TypeId type, boolean constant) {
        this.name = name;
        this.type = type;
        this.constant = constant;
    }

    public String getName() {
        return name;
    }

    public TypeId getType() {
        return type;
    }

    public boolean isConstant() {
        return constant;
    }
}
