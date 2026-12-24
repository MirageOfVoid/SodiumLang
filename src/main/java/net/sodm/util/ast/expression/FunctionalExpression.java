package net.sodm.util.ast.expression;

import net.sodm.lib.function.FunctionParameter;
import net.sodm.util.MetadataContainer;
import net.sodm.util.Pair;
import net.sodm.util.Triple;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

import java.util.List;

public class FunctionalExpression extends MetadataContainer<Triple<List<FunctionParameter>, String, Boolean>> implements AstNode {
    private final String name;
    private final List<AstNode> arguments;

    public FunctionalExpression(String name, List<AstNode> arguments) {
        this.name = name;
        this.arguments = arguments;
    }

    public String getName() {
        return name;
    }

    public List<AstNode> getArguments() {
        return arguments;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("(");
        for (int i = 0; i < arguments.size(); i++) {
            builder.append(arguments.get(i));
            if (i != arguments.size() - 1)
                builder.append(", ");
        }
        builder.append(")");
        return name + builder;
    }
}
