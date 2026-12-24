package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.expression.ArrayElementExpression;

public class ArrayIndexAssignmentStatement implements AstNode {

    private final AstNode array;
    private final AstNode index;
    private final AstNode value;

    public ArrayIndexAssignmentStatement(AstNode array, AstNode index, AstNode value) {
        this.array = array;
        this.index = index;
        this.value = value;
    }

    public ArrayIndexAssignmentStatement(ArrayElementExpression array, AstNode value) {
        this(array.getArray(), array.getIndex(), value);
    }

    public AstNode getArray() {
        return array;
    }

    public AstNode getIndex() {
        return index;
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
        return array + "[" + index + "] = " + value;
    }
}
