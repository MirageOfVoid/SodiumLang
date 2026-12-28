package net.sodm.util.type;

public enum PrimitiveType implements Type {
    VOID("void-type"),
    NONE("none-type"),

    INT("int"),
    FLOAT("float"),
    BOOL("bool"),
    CHAR("char"),
    STR("str"),

    FUNCTION_REF("function-ref");

    private final String typeName;

    PrimitiveType(String typeName) {
        this.typeName = typeName;
    }

    @Override
    public String typeName() {
        return typeName;
    }

    @Override
    public String toString() {
        return "<" + typeName + ">";
    }
}
