package net.sodm.util.ast.statement;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.value.Value;

public class VarAssignmentStatement implements AstNode {

    private final String name;
    private final AstNode newValue;

    public VarAssignmentStatement(String name, AstNode newValue) {
        this.name = name;
        this.newValue = newValue;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    public String getName() {
        return name;
    }

    public AstNode getNewValue() {
        return newValue;
    }

    @Override
    public String toString() {
        return name + " = " + newValue;
    }
}
