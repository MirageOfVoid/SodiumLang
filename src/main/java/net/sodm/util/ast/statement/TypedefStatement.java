package net.sodm.util.ast.statement;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.Type;
import net.sodm.util.type.TypeId;

// typedef string = char[]
public class TypedefStatement extends MetadataContainer<Type> implements AstNode {
    private final String name;
    private final TypeId target;

    public TypedefStatement(String name, TypeId targetType) {
        this.name = name;
        this.target = targetType;
    }

    public String getName() {
        return name;
    }

    public TypeId getTargetType() {
        return target;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return null;
    }
}
