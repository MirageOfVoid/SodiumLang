package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.Operator;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.FloatValue;
import net.sodm.util.value.primitives.IntValue;

public class Minus implements Operator {
    @Override
    public OperatorType getType() {
        return OperatorType.MINUS;
    }

    @Override
    public Value apply(Value left, Value right) {
        if (left instanceof IntValue i_left) {
            return IntValue.of(i_left.get() - ((IntValue) right).get());
        }
        return new FloatValue(((FloatValue) left).get() - ((FloatValue) right).get());
    }

    @Override
    public boolean applies(Type left, Type right) {
        return (left == PrimitiveType.INT && right == PrimitiveType.INT) || (left == PrimitiveType.FLOAT && right == PrimitiveType.FLOAT);
    }
}
