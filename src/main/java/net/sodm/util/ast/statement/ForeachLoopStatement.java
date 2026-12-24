package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ForeachLoopStatement implements AstNode {
    private final String iterator;
    private final AstNode array;
    private final AstNode iteration;

    public ForeachLoopStatement(String iterator, AstNode array, AstNode iteration) {
        this.iterator = iterator;
        this.array = array;
        this.iteration = iteration;
    }

    public String getIterator() {
        return iterator;
    }

    public AstNode getArray() {
        return array;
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
        return "foreach " + iterator + " in " + array + " ...";
    }
}
