package net.sodm.util.ast.expression;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.ArrayType;

import java.util.List;

public class ParsedArrayExpression extends MetadataContainer<ArrayType> implements AstNode {
    private final List<AstNode> values;

    public ParsedArrayExpression(List<AstNode> values) {
        this.values = values;
    }

    public List<AstNode> getValues() {
        return values;
    }

    @Override
    public String toString() {
        return values.toString();
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
