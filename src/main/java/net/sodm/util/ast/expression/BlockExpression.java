package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.statement.ReturnStatement;
import net.sodm.util.ast.statement.YieldStatement;

import java.util.ArrayList;
import java.util.List;

public class BlockExpression implements AstNode {

    private final List<AstNode> statements;

    public BlockExpression(List<AstNode> statements) {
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
            if (statement instanceof YieldStatement || statement instanceof ReturnStatement) {
                builder.append("\t...\n");
                builder.append("\t").append(statement).append("\n");
                builder.append("\t...\n");
                break;
            }
        }
        builder.append("}");
        return builder.toString();
    }
}
