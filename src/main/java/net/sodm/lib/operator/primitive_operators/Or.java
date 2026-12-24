package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.Operator;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.BoolValue;

public class Or implements Operator {
    @Override
    public OperatorType getType() {
        return OperatorType.OR;
    }

    @Override
    public Value apply(Value left, Value right) {
        return BoolValue.of(((BoolValue) left).get() || ((BoolValue) right).get());
    }

    @Override
    public boolean applies(Type left, Type right) {
        return left == PrimitiveType.BOOL && left == right;
    }
}
