package net.sodm.lexer;

public class TokenizingError extends RuntimeException {
    public TokenizingError(String message) {
        super(message);
    }
}
