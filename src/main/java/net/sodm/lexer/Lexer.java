package net.sodm.lexer;

import net.sodm.util.token.Token;
import net.sodm.util.token.TokenRegistry;
import net.sodm.util.token.TokenType;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    public static List<Token> tokenize(List<String> input) {
        return new Lexer(input).tokenize();
    }

    private final List<String> input;
    private final List<Token> tokens;
    private int line = 0;
    private int pos = 0;

    public Lexer(List<String> input) {
        this.input = input;
        this.tokens = new ArrayList<>();
    }

    private Token tokenizeOperator() {
//        System.out.println("tokenize_operator");
        char c = peek();
        char c1 = peek(1);

        if (c == '.' && c1 == '.' && peek(2) == '.') {
            int p = pos;
            pos += 3;
            return new Token(line, p, TokenType.EMPTY_STMT);
        }

        String current = String.valueOf(c);
        String both = current + c1;

        if (TokenRegistry.isOperator(both)) {
            Token token = new Token(line, pos, both, TokenRegistry.getOperator(both));
            pos += 2;
            return token;
        }
        if (TokenRegistry.isOperator(current)) {
            Token token = new Token(line, pos, current, TokenRegistry.getOperator(current));
            pos++;
            return token;
        }

        return new Token(line, pos, TokenType.INVALID_OP);
    }
    private Token tokenizeWord() {
//        System.out.println("tokenize_word");
        char current;
        StringBuilder buffer = new StringBuilder();
        int p = pos;

        while (Character.isLetterOrDigit(current = peek()) || current == '_') {
            buffer.append(current);
            pos++;
        }

        String s = buffer.toString();
        if (TokenRegistry.isKeyword(s))
            return new Token(line, p, TokenRegistry.getKeyword(s));

        return new Token(line, p, s, TokenType.ID);
    }
    private Token tokenizeNumLit() {
//        System.out.println("tokenize_num");
        char current;
        StringBuilder buffer = new StringBuilder();
        int p = pos;

        while (Character.isDigit(current = peek()) || current == '.' || current == 'f') {
            if (current == '.') {
                if (buffer.indexOf(".") != -1)
                    throw new TokenizingError("Illegal float format: '" + buffer + ".' at line " + (line + 1) + " pos " + (p + 1));
                if (peek(1) == '.') {
                    tokens.add(new Token(line, p, buffer.toString(), TokenType.INT_LIT));
                    pos += 2;
                    tokens.add(new Token(line, pos, TokenType.RANGE));
                    return nextToken();
                }
            }
            buffer.append(current);
            pos++;
            if (current == 'f')
                break;
        }

        if (buffer.indexOf(".") != -1 || buffer.indexOf("f") != -1)
            return new Token(line, p, buffer.toString(), TokenType.FLOAT_LIT);
        return new Token(line, p, buffer.toString(), TokenType.INT_LIT);
    }
    private Token tokenizeCharLit() {
//        System.out.println("tokenize_char");
        char current;
        StringBuilder buffer = new StringBuilder();
        int p = pos;
        pos++;

        while ((current = peek()) != '\'') {
            if (current == '\n' || current == '\0')
                throw new TokenizingError("Cannot find closing quote (') at line " + (line + 1) + "; open at pos " + (p + 1));
            buffer.append(current);
            pos++;
        }
        pos++;

        if (buffer.length() != 1)
            throw new TokenizingError("Illegal character literal format: " + buffer + " at line " + (line + 1) + " pos " + (p + 1));

        return new Token(line, p, buffer.toString(), TokenType.CHAR_LIT);
    }
    private Token tokenizeStrLit() {
//        System.out.println("tokenize_str");
        char current;
        StringBuilder buffer = new StringBuilder();
        int p = pos;
        pos++;

        while ((current = peek()) != '"') {
            if (current == '\n' || current == '\0')
                throw new TokenizingError("Cannot find closing quote (\") at line " + (line + 1) + "; open at pos " + (p + 1));
            buffer.append(current);
            pos++;
        }
        pos++;

        return new Token(line, p, buffer.toString(), TokenType.STR_LIT);
    }
    public Token nextToken() {
        char current = peek();

        while (true) {
            if (current == '\0') {
                return new Token(line, pos, TokenType.EOF);
            }
            else if (current == '\n' || current == ';') {
                Token token = new Token(line, pos, TokenType.STMT_END);
                line++;
                pos = 0;
                return token;
            } else if (current == ' ' || current == '\t') {
                pos++;
                current = peek();
            } else break;
        }
        if (Character.isLetter(current) || current == '_')
            return tokenizeWord();
        else if (Character.isDigit(current))
            return tokenizeNumLit();
        else if (current == '"')
            return tokenizeStrLit();
        else if (current == '\'')
            return tokenizeCharLit();
        else
            return tokenizeOperator();
    }
    public List<Token> tokenize() {
        Token token;

        do {
            token = nextToken();
            tokens.add(token);
        } while (token.getType() != TokenType.EOF);

        if (tokens.getLast().getType() != TokenType.EOF)
            tokens.add(new Token(line, pos, TokenType.EOF));

        return tokens;
    }

    private char peek(int i) {
        int tempL = line;
        int tempP = pos + i;
        while (tempL < input.size() && tempP >= input.get(tempL).length()) {
            tempP -= input.get(tempL).length();
            tempL++;
        }
        if (tempL >= input.size())
            return '\0';
        return input.get(tempL).charAt(tempP);
    }
    private char peek() {
        return peek(0);
    }
    private char next() {
        return peek(1);
    }
}
