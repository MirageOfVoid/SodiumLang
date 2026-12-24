package net.sodm.util.token;

import java.util.List;

public class TokenStream {
    private final List<Token> tokens;
    private final Token first;
    // eof default
    private final Token last;

    public TokenStream(List<Token> tokens) {
        this.tokens = tokens;
        this.first = tokens.isEmpty() ? new Token(0, 0, TokenType.EOF) : tokens.getFirst();
        this.last = tokens.isEmpty() ? first : tokens.getLast();
    }

    public Token getFirst() {
        return first;
    }

    public Token getLast() {
        return last;
    }

    public List<Token> toList() {
        return tokens;
    }

    public Token at(int index) {
        return tokens.get(index);
    }
}
