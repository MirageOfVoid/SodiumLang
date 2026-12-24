package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.Operator;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.BoolValue;

public class Neq implements Operator {
    @Override
    public OperatorType getType() {
        return OperatorType.NOT_EQUAL;
    }

    @Override
    public Value apply(Value left, Value right) {
        return BoolValue.of(!left.equals(right));
    }

    @Override
    public boolean applies(Type left, Type right) {
        return left == right || right == PrimitiveType.NONE || left == PrimitiveType.NONE;
    }
}
