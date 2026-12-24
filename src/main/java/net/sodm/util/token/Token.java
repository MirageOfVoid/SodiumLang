package net.sodm.util.token;

public class Token {
    private final int line;
    private final int pos;
    private final String value;
    private final TokenType type;

    public Token(int lineIndex, int posIndex, String value, TokenType type) {
        this.line = lineIndex + 1;
        this.pos = posIndex + 1;
        this.value = value;
        this.type = type;
    }

    public Token(int lineIndex, int posIndex, TokenType type) {
        this.line = lineIndex + 1;
        this.pos = posIndex + 1;
        this.value = type.s;
        this.type = type;
    }

    public static final Token EOF = new Token();

    private Token() {
        this.line = -1;
        this.pos = -1;
        this.value = "<eof>";
        this.type = TokenType.EOF;
    }

    public int getLine() {
        return line;
    }

    public int getPos() {
        return pos;
    }

    public String getValue() {
        return value;
    }

    public TokenType getType() {
        return type;
    }
}
