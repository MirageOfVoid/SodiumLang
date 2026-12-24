package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

import java.util.ArrayList;
import java.util.List;

public class BlockStatement implements AstNode {

    private final List<AstNode> statements;

    public BlockStatement(List<AstNode> statements) {
        this.statements = new ArrayList<>(statements);
    }

    public List<AstNode> getStatements() {
        return statements;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("{\n");
        for (AstNode statement : statements) {
            builder.append("\t").append(statement).append("\n");
        }
        builder.append("}");
        return builder.toString();
    }
}
