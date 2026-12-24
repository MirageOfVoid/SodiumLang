package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class EmptyStatement implements AstNode {

    public static final AstNode INSTANCE = new EmptyStatement();

    private EmptyStatement() { }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "...";
    }
}
