package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class GetArraySizeExpression implements AstNode {
    private final AstNode expr;

    public GetArraySizeExpression(AstNode expr) {
        this.expr = expr;
    }

    public AstNode getExpr() {
        return expr;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "arraysize(" + expr + ")";
    }
}
