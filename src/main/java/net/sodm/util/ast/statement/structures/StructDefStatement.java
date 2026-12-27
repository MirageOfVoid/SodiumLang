package net.sodm.util.ast.statement.structures;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;

public class StructDefStatement implements AstNode {
    public static class Builder {
        public StructDefStatement build() {
            return new StructDefStatement();
        }
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return null;
    }
}
