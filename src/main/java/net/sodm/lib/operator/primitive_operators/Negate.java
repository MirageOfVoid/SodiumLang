package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.Operator;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.FloatValue;
import net.sodm.util.value.primitives.IntValue;

public class Negate implements Operator {
    @Override
    public OperatorType getType() {
        return OperatorType.NEGATE;
    }

    @Override
    public Value apply(Value left, Value right) {
        if (right instanceof IntValue i)
            return IntValue.of(-i.get());
        return new FloatValue(-((FloatValue) right).get());
    }

    @Override
    public boolean applies(Type left, Type right) {
        return left == PrimitiveType.VOID && (right == PrimitiveType.INT || right == PrimitiveType.FLOAT);
    }
}
