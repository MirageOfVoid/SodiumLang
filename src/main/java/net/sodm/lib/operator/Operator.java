package net.sodm.lib.operator;

import net.sodm.util.type.Type;
import net.sodm.util.value.Value;

public interface Operator {
    OperatorType getType();

    Value apply(Value left, Value right);

    boolean applies(Type left, Type right);
}
