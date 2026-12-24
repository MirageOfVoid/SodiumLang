package net.sodm.util.ast.expression;

import net.sodm.lib.operator.Operator;
import net.sodm.lib.operator.OperatorType;
import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class UnaryExpression extends MetadataContainer<Operator> implements AstNode {

    private final AstNode operand;
    private final OperatorType operatorType;

    public UnaryExpression(AstNode operand, OperatorType operatorType) {
        this.operand = operand;
        this.operatorType = operatorType;
    }

    public AstNode getOperand() {
        return operand;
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
        return operatorType.toString() + operand;
    }
}
