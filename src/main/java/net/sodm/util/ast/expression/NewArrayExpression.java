package net.sodm.util.ast.expression;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.ArrayType;
import net.sodm.util.type.TypeId;

public class NewArrayExpression extends MetadataContainer<ArrayType> implements AstNode {
    private final TypeId.ArrayId typeId;
    private final AstNode size;

    public NewArrayExpression(TypeId.ArrayId typeId, AstNode size) {
        this.typeId = typeId;
        this.size = size;
    }

    public TypeId.ArrayId getTypeId() {
        return typeId;
    }

    public AstNode getSize() {
        return size;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("new " + typeId.id());
        for (int i = 0; i < builder.length(); i++) {
            if (builder.charAt(i) == '[') {
                builder.insert(i + 1, size);
                break;
            }
        }
        return builder.toString();
    }
}
