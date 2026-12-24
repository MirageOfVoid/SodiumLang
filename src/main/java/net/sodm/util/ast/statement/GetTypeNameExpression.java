package net.sodm.util.ast.statement;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.Type;

public class GetTypeNameExpression extends MetadataContainer<Type> implements AstNode {
    private final AstNode expr;

    public GetTypeNameExpression(AstNode expr) {
        this.expr = expr;
    }

    public AstNode getExpr() {
        return expr;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "typename(" + expr + ")";
    }
}
