package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class FieldAccessExpression implements AstNode {

    private final AstNode parent;

    public FieldAccessExpression(AstNode parent) {
        this.parent = parent;
    }

    public AstNode getParent() {
        return parent;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return null;
    }
}
