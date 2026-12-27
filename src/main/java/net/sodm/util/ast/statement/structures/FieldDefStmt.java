package net.sodm.util.ast.statement.structures;

import org.jetbrains.annotations.Nullable;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.TypeId;

class FieldDefStmt implements AstNode {
    private final String name;
    private final TypeId type;
    @Nullable
    private final AstNode initialValue;

    public FieldDefStmt(String name, TypeId type, @Nullable AstNode initialValue) {
        this.name = name;
        this.type = type;
        this.initialValue = initialValue;
    }

    public String getName() {
        return name;
    }

    public TypeId getType() {
        return type;
    }

    public @Nullable AstNode getInitialValue() {
        return initialValue;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return null;
    }
}
