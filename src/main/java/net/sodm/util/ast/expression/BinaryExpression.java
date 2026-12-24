package net.sodm.util.ast.expression;

import net.sodm.lib.operator.Operator;
import net.sodm.lib.operator.OperatorType;
import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class BinaryExpression extends MetadataContainer<Operator> implements AstNode {
    private final AstNode left;
    private final AstNode right;
    private final OperatorType operatorType;

    public BinaryExpression(AstNode left, AstNode right, OperatorType operatorType) {
        this.left = left;
        this.right = right;
        this.operatorType = operatorType;
    }

    public AstNode getLeft() {
        return left;
    }

    public AstNode getRight() {
        return right;
    }

    public OperatorType getOperatorType() {
        return operatorType;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return left + " " + operatorType.toString() + " " + right;
    }
}
