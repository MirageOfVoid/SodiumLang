package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.Operator;
import net.sodm.lib.operator.OperatorType;

import java.util.HashMap;
import java.util.Map;

public class PrimitiveTypeOperators {
    private PrimitiveTypeOperators() {}

    public static final Operator PLUS = new Plus();
    public static final Operator MINUS = new Minus();
    public static final Operator MUL = new Mul();
    public static final Operator DIV = new Div();
    public static final Operator MOD = new Mod();
    public static final Operator EQ = new Eq();
    public static final Operator NEQ = new Neq();
    public static final Operator LESS = new Less();
    public static final Operator LESS_EQ = new LessEq();
    public static final Operator GREATER = new Greater();
    public static final Operator GREATER_EQ = new GreaterEq();
    public static final Operator OR = new Or();
    public static final Operator AND = new And();
    public static final Operator NEGATE = new Negate();
    public static final Operator NOT = new Not();

    public static final Map<OperatorType, Operator> TYPE_OPERATOR_MAP = new HashMap<>();

    public static void upload() {
        TYPE_OPERATOR_MAP.put(OperatorType.PLUS, PLUS);
        TYPE_OPERATOR_MAP.put(OperatorType.MINUS, MINUS);
        TYPE_OPERATOR_MAP.put(OperatorType.MUL, MUL);
        TYPE_OPERATOR_MAP.put(OperatorType.DIV, DIV);
        TYPE_OPERATOR_MAP.put(OperatorType.MOD, MOD);
        TYPE_OPERATOR_MAP.put(OperatorType.EQUAL, EQ);
        TYPE_OPERATOR_MAP.put(OperatorType.NOT_EQUAL, NEQ);
        TYPE_OPERATOR_MAP.put(OperatorType.LESS, LESS);
        TYPE_OPERATOR_MAP.put(OperatorType.LESS_EQUAL, LESS_EQ);
        TYPE_OPERATOR_MAP.put(OperatorType.GREATER, GREATER);
        TYPE_OPERATOR_MAP.put(OperatorType.GREATER_EQUAL, GREATER_EQ);
        TYPE_OPERATOR_MAP.put(OperatorType.OR, OR);
        TYPE_OPERATOR_MAP.put(OperatorType.AND, AND);
        TYPE_OPERATOR_MAP.put(OperatorType.NEGATE, NEGATE);
        TYPE_OPERATOR_MAP.put(OperatorType.NOT, NOT);
    }
}
