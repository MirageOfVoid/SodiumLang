package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class DoubleQuestOperatorExpression implements AstNode {
    private final AstNode left;
    private final AstNode right;

    public DoubleQuestOperatorExpression(AstNode left, AstNode right) {
        this.left = left;
        this.right = right;
    }

    public AstNode getLeft() {
        return left;
    }

    public AstNode getRight() {
        return right;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return left + " ?? " + right;
    }
}
