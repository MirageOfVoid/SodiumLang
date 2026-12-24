package net.sodm.util.ast.expression;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

// ::func
public class FunctionRefExpression extends MetadataContainer<FunctionSignature> implements AstNode {

    private final String name;

    public FunctionRefExpression(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "::" + name;
    }
}
