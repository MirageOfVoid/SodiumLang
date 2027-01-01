package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import org.jetbrains.annotations.Nullable;

public class CaseStatement implements AstNode {
    @Nullable
    private final AstNode condition;
    private final AstNode value;

    public CaseStatement(@Nullable AstNode condition, AstNode value) {
        this.condition = condition;
        this.value = value;
    }

    public @Nullable AstNode getCondition() {
        return condition;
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
        if (condition == null)
            return "default -> " + value;
        return "case " + condition + " -> " + value;
    }
}
