package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ForLoopStatement implements AstNode {
    private final VarDeclarationStatement counter;
    private final AstNode condition;
    private final AstNode iteration;
    private final AstNode iterationEnd;

    public ForLoopStatement(VarDeclarationStatement counter, AstNode condition, AstNode iteration, AstNode iterationEnd) {
        this.counter = counter;
        this.condition = condition;
        this.iteration = iteration;
        this.iterationEnd = iterationEnd;
    }

    public AstNode getIterationEnd() {
        return iterationEnd;
    }

    public VarDeclarationStatement getCounter() {
        return counter;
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
        return "for " + counter + " while " + condition + (iterationEnd instanceof EmptyStatement ? "" : ", " + iterationEnd) + " ...";
    }
}
