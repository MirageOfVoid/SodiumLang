package net.sodm.util.ast;

public interface AstNode {
    <T> T accept(AstVisitor<T> visitor);
}
