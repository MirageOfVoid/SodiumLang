package net.sodm.util.ast.statement;

import net.sodm.util.MetadataContainer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.type.Type;
import net.sodm.util.type.TypeId;

public class VarDeclarationStatement extends MetadataContainer<Type> implements AstNode {

    private final boolean constant;
    private final AstNode value;
    private final boolean noneable;
    private final TypeId type;
    private final String name;

    public VarDeclarationStatement(String name, TypeId typeId, boolean noneable, boolean constant, AstNode value) {
        this.value = value;
        this.name = name;
        this.type = typeId;
        this.noneable = noneable;
        this.constant = constant;
    }

    public boolean isConstant() {
        return constant;
    }

    public AstNode getValue() {
        return value;
    }

    public boolean isNoneable() {
        return noneable;
    }

    public TypeId getType() {
        return type;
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
        String token = constant ? "const" : "var";
        String type = this.type == null ? "" : (": " + this.type + (noneable ? "?" : ""));
        return token + " " + name + type + " = " + value;
    }
}
