package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class BreakStatement extends RuntimeException implements AstNode {
    public static final AstNode INSTANCE = new BreakStatement();

    private BreakStatement() {
        super("", null, false, false);
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "break";
    }
}
