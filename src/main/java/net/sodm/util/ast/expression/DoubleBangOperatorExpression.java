package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class DoubleBangOperatorExpression implements AstNode {

    private final AstNode value;

    public DoubleBangOperatorExpression(AstNode value) {
        this.value = value;
    }

    public AstNode getValue() {
        return value;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return value + "!!";
    }
}
