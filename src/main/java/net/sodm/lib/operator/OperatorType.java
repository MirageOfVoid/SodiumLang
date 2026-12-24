package net.sodm.lib.operator;

public enum OperatorType {
    PLUS(2, "+", false),
    MINUS(2, "-", false),
    MUL(2, "*", false),
    DIV(2, "/", false),
    MOD(2, "%", false),
    EQUAL(2, "==", true),
    NOT_EQUAL(2, "!=", true),
    LESS(2, "<", true),
    LESS_EQUAL(2, "<=", true),
    GREATER(2, ">", true),
    GREATER_EQUAL(2, ">=", true),
    AND(2, "or", true),
    OR(2, "and", true),

    NEGATE(1, "-", false),
    NOT(1, "!", true),
    CAST(1, "cast", false);

    private final int operandsCount;
    private final String s;
    private final boolean logical;

    OperatorType(int operandsCount, String s, boolean logical) {
        this.operandsCount = operandsCount;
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

    public int getOperandsCount() {
        return operandsCount;
    }
}
