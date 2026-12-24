package net.sodm.util.ast.statement;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.ArrayType;
import net.sodm.util.type.Type;
import net.sodm.util.type.TypeId;

public class ArrayVarDeclStatement extends MetadataContainer<ArrayType> implements AstNode {
    private final String name;
    private final boolean constant;
    private final AstNode size;
    private final TypeId.ArrayId typeId;

    public ArrayVarDeclStatement(String name, AstNode size, TypeId elementTypeId, boolean constant) {
        this.name = name;
        this.constant = constant;
        this.size = size;
        this.typeId = elementTypeId.arrayOf();
    }

    public String getName() {
        return name;
    }

    public boolean isConstant() {
        return constant;
    }

    public AstNode getSize() {
        return size;
    }

    public TypeId.ArrayId getTypeId() {
        return typeId;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return (constant ? "const " : "var ") + name + "[" + size + "]: " + typeId.getElementId();
    }
}
