package net.sodm.lib.operator.primitive_operators;

import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.Operator;
import net.sodm.util.type.ArrayType;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.type.Type;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.FloatValue;
import net.sodm.util.value.primitives.IntValue;
import net.sodm.util.value.primitives.StringValue;

public class Plus implements Operator {
    @Override
    public OperatorType getType() {
        return OperatorType.PLUS;
    }

    @Override
    public Value apply(Value left, Value right) {
        if (left instanceof StringValue || right instanceof StringValue)
            return new StringValue(left.toString() + right.toString());
        if (left instanceof IntValue i_left) {
            return IntValue.of(i_left.get() + ((IntValue) right).get());
        }
        return new FloatValue(((FloatValue) left).get() + ((FloatValue) right).get());
    }

    @Override
    public boolean applies(Type left, Type right) {
        return (left == PrimitiveType.INT && right == PrimitiveType.INT)
                || (left == PrimitiveType.FLOAT && right == PrimitiveType.FLOAT)
                || (left == PrimitiveType.STR || right == PrimitiveType.STR);
    }
}
