package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.ArrayType;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.value.Value;

public class ValueExpression implements AstNode {

    private final Value value;

    public ValueExpression(Value value) {
        this.value = value;
    }

    public Value getValue() {
        return value;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        if (value.type() == PrimitiveType.STR)
            return "\"" + value + "\"";
        return value.toString();
    }
}
