package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ArrayElementExpression implements AstNode {
    private final AstNode array;
    private final AstNode index;

    public ArrayElementExpression(AstNode array, AstNode index) {
        this.array = array;
        this.index = index;
    }

    public AstNode getArray() {
        return array;
    }

    public AstNode getIndex() {
        return index;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return array + "[" + index + "]";
    }
}
