package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ContinueStatement extends RuntimeException implements AstNode {
    public static final AstNode INSTANCE = new ContinueStatement();

    private ContinueStatement() {
        super("", null, false, false);
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "continue";
    }
}
