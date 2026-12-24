package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class TernaryExpression implements AstNode {

    // if condition is true
    private final AstNode expr1;
    // if condition is false
    private final AstNode expr2;
    private final AstNode condition;

    public TernaryExpression(AstNode expr1, AstNode expr2, AstNode condition) {
        this.expr1 = expr1;
        this.expr2 = expr2;
        this.condition = condition;
    }

    public AstNode getExpr1() {
        return expr1;
    }

    public AstNode getExpr2() {
        return expr2;
    }

    public AstNode getCondition() {
        return condition;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return expr1 + " if " + condition + " else " + expr2;
    }
}
