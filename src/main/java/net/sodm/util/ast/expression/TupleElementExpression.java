package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class TupleElementExpression implements AstNode {
    private final AstNode tuple;
    private final AstNode index;

    public TupleElementExpression(AstNode tuple, AstNode index) {
        this.tuple = tuple;
        this.index = index;
    }

    public AstNode getTuple() {
        return tuple;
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
        return tuple + ".(" + index +")";
    }
}
