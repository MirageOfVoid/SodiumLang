package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class ObjectAccessExpression implements AstNode {
    private final AstNode parent;
    private final String elementName;

    public ObjectAccessExpression(AstNode parent, String elementName) {
        this.parent = parent;
        this.elementName = elementName;
    }

    public AstNode getParent() {
        return parent;
    }

    public String getElementName() {
        return elementName;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return null;
    }
}
