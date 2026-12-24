package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class IfElseStatement implements AstNode {
    private final AstNode condition;
    private final AstNode statement1;
    private final AstNode statement2;

    public IfElseStatement(AstNode condition, AstNode statement1, AstNode statement2) {
        this.condition = condition;
        this.statement1 = statement1;
        this.statement2 = statement2;
    }

    public AstNode getCondition() {
        return condition;
    }

    public AstNode getStatement1() {
        return statement1;
    }

    public AstNode getStatement2() {
        return statement2;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "if " + condition + " ..." + (statement2 == null ? "" : " else ...");
    }
}
