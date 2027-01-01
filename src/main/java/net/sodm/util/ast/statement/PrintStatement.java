package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class PrintStatement implements AstNode {

    private final AstNode value;
    private final boolean ln;

    public PrintStatement(AstNode value, boolean ln) {
        this.value = value;
        this.ln = ln;
    }

    public AstNode getValue() {
        return value;
    }

    public boolean isLn() {
        return ln;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        if (ln)
            return "println(" + value + ")";
        return "print(" + value + ")";
    }
}
