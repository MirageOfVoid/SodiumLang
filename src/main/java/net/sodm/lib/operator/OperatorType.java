package net.sodm.lib.operator;

public enum OperatorType {
    PLUS("+", false),
    MINUS("-", false),
    MUL("*", false),
    DIV("/", false),
    MOD("%", false),
    EQUAL("==", true),
    NOT_EQUAL("!=", true),
    LESS("<", true),
    LESS_EQUAL("<=", true),
    GREATER(">", true),
    GREATER_EQUAL(">=", true),
    AND("or", true),
    OR("and", true),

    NEGATE("-", false),
    NOT("!", true);

    private final String s;
    private final boolean logical;

    OperatorType(String s, boolean logical) {
        this.s = s;
        this.logical = logical;
    }

    public boolean isLogical() {
        return logical;
    }

    @Override
    public String toString() {
        return s;
    }
}
