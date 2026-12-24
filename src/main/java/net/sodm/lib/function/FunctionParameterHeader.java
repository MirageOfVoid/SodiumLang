package net.sodm.lib.function;

import net.sodm.util.type.TypeId;

public class FunctionParameterHeader {
    private final String name;
    private final TypeId type;
    private final boolean noneable;
    private final boolean constant;

    public FunctionParameterHeader(String name, TypeId type, boolean noneable, boolean constant) {
        this.name = name;
        this.type = type;
        this.noneable = noneable;
        this.constant = constant;
    }

    public String getName() {
        return name;
    }

    public TypeId getType() {
        return type;
    }

    public boolean isNoneable() {
        return noneable;
    }

    public boolean isConstant() {
        return constant;
    }
}
