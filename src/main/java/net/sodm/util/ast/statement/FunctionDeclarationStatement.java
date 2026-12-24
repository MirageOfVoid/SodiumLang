package net.sodm.util.ast.statement;

import net.sodm.lib.function.FunctionParameterHeader;
import net.sodm.util.MetadataContainer;
import net.sodm.util.Pair;
import net.sodm.util.Triple;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.Type;
import net.sodm.util.type.TypeId;

import java.util.List;

public class FunctionDeclarationStatement extends MetadataContainer<String> implements AstNode {
    private final String name;
    private final List<FunctionParameterHeader> parameters;
    private final TypeId returnType;
    private final boolean noneable;
    private final BlockStatement body;

    public FunctionDeclarationStatement(String name, List<FunctionParameterHeader> parameters, TypeId returnType, boolean noneable, BlockStatement body) {
        this.name = name;
        this.parameters = parameters;
        this.returnType = returnType;
        this.noneable = noneable;
        this.body = body;
    }

    public BlockStatement getBody() {
        return body;
    }

    public String getName() {
        return name;
    }

    public List<FunctionParameterHeader> getParameters() {
        return parameters;
    }

    public TypeId getReturnType() {
        return returnType;
    }

    public boolean isNoneable() {
        return noneable;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        // function func(i: int, s: char[]): void {}

        StringBuilder builder = new StringBuilder("(");
        for (int i = 0; i < parameters.size(); i++) {
            builder.append(parameters.get(i));
            if (i != parameters.size() - 1)
                builder.append(", ");
        }
        builder.append(")");
        return "function " + name + builder + ": " + returnType.id() + " { ... }";
    }
}
