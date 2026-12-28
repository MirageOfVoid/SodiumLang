package net.sodm.util.ast.expression;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.TupleType;

import java.util.List;

public class ParsedTupleExpression extends MetadataContainer<TupleType> implements AstNode {
    private final List<AstNode> values;

    public ParsedTupleExpression(List<AstNode> values) {
        this.values = values;
    }

    public List<AstNode> getValues() {
        return values;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("(");
        for (int i = 0; i < values.size(); i++) {
            builder.append(values.get(i));
            if (i != values.size() - 1)
                builder.append(", ");
        }
        builder.append(")");
        return builder.toString();
    }
}
