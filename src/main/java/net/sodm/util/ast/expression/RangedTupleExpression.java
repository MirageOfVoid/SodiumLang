package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class RangedTupleExpression implements AstNode {
    private final AstNode min;
    private final AstNode max;

    public RangedTupleExpression(AstNode min, AstNode max) {
        this.min = min;
        this.max = max;
    }

    public AstNode getMin() {
        return min;
    }

    public AstNode getMax() {
        return max;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return min + ".." + max;
    }
}
