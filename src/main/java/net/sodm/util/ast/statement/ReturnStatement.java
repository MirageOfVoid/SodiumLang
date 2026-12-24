package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ReturnStatement extends RuntimeException implements AstNode {
    private final AstNode value;

    public ReturnStatement(AstNode value) {
        super("", null, false, false);
        this.value = value;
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
        return "return " + value;
    }
}
