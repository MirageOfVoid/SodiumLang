package net.sodm.lib.operator;

import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

import java.util.Objects;
import java.util.function.BinaryOperator;

public class OverloadedOperator implements Operator {
    private final OperatorType type;
    private final BinaryOperator<Value> function;
    private final Type resultType;
    private final Type leftType;
    private final Type rightType;

    public OverloadedOperator(OperatorType type, BinaryOperator<Value> function, Type resultType, Type leftType, Type rightType) {
        this.type = type;
        this.function = function;
        this.resultType = resultType;
        this.leftType = leftType;
        this.rightType = rightType;
    }

    @Override
    public OperatorType getType() {
        return type;
    }

    @Override
    public Value apply(Value left, Value right) {
        return function.apply(left, right);
    }

    @Override
    public boolean applies(Type left, Type right) {
        // todo
        return left == this.leftType && right == this.rightType;
    }

    public Type getResultType() {
        return resultType;
    }

    public Type getLeftType() {
        return leftType;
    }

    public Type getRightType() {
        return rightType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, leftType, rightType);
    }
}
