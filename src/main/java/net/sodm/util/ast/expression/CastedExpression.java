package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.TypeId;

public class CastedExpression implements AstNode {

    private final AstNode value;
    private final TypeId targetType;

    public CastedExpression(AstNode value, TypeId targetType) {
        this.value = value;
        this.targetType = targetType;
    }

    public AstNode getValue() {
        return value;
    }

    public TypeId getTargetType() {
        return targetType;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
