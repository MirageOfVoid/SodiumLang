package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class DoWhileLoopStatement implements AstNode {

    private final AstNode condition;
    private final AstNode iteration;

    public DoWhileLoopStatement(AstNode condition, AstNode iteration) {
        this.condition = condition;
        this.iteration = iteration;
    }

    public AstNode getCondition() {
        return condition;
    }

    public AstNode getIteration() {
        return iteration;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "do ... while " + condition;
    }
}
