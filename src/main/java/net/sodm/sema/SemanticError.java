package net.sodm.sema;

import net.sodm.util.ast.AstNode;

public class SemanticError extends RuntimeException {
    public SemanticError(String message, Object... args) {
        super(message.formatted(args));
    }

    public SemanticError(String message) {
        super(message);
    }

    @Override
    public String getMessage() {
        return super.getMessage() + (string == null ? "" : ":\n" + string);
    }

    private AstNode string = null;

    public SemanticError at(AstNode string) {
        this.string = string;
        return this;
    }
}
