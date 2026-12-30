package net.sodm.lexer;

import net.sodm.util.token.Token;
import net.sodm.util.token.TokenRegistry;
import net.sodm.util.token.TokenType;

import java.util.*;

public class Lexer {
    public static List<Token> tokenize(List<String> input) {
        return new Lexer(input).tokenize();
    }

    private final List<String> input;
    private final List<Token> tokens;
    private int line = 0;
    private int pos = 0;

    private final Map<String, List<Token>> macros = new HashMap<>();

    public Lexer(List<String> input) {
        this.input = input;
        this.tokens = new ArrayList<>();

        macros.put("ln", List.of(
                new Token(0, 0, "\n", TokenType.STR_LIT)
        ));
        macros.put("os", List.of(
                new Token(0, 0, System.getProperty("os.name"), TokenType.STR_LIT)
        ));

    }

    private Token tokenizeOperator() {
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

        int p = pos;
        pos++;
        return new Token(line, p, String.valueOf(c), TokenType.INVALID_OP);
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
            else if (current == '\n') {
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

    private List<Token> expandMacro(String name) {
        return expandMacro(name, new HashSet<>());
    }

    private List<Token> expandMacro(String name, HashSet<String> activeMacros) {
        if (!activeMacros.add(name))
            throw new TokenizingError("Cyclic macro '" + name + "' expansion detected");
        List<Token> body = macros.get(name);
        if (body == null)
            throw new TokenizingError("Cannot find macro '" + name + "'");
        List<Token> result = new ArrayList<>();
        boolean expand = false;
        for (Token token : body) {
            if (token.getType() == TokenType.MACRO_EXPANSION) {
                if (expand)
                    throw new TokenizingError("Unexpected '#' inside macro '" + name + "'");
                expand = true;
                continue;
            }
            if (expand) {
                if (token.getType() != TokenType.ID)
                    throw new TokenizingError("Illegal macro name: token '" + token.getType() + "'");
                expand = false;
                result.addAll(expandMacro(token.getValue(), activeMacros));
                continue;
            }

            result.add(token);
        }
        if (expand)
            throw new TokenizingError("Macro name expected after '#' in macro '" + name + "'");
        return result;
    }

    public List<Token> tokenize() {
        Token token;

        do {
            token = nextToken();

            if (token.getType() == TokenType.MACRO_EXPANSION) {
                Token macroName = nextToken();
                if (macroName.getType() != TokenType.ID)
                    throw new TokenizingError("Illegal macro name: token '" + macroName.getType() + "'");
//                List<Token> l = macros.get(macroName.getValue());
//                if (l == null)
//                    throw new TokenizingError("Cannot find macro '" + macroName.getValue() + "'");
//                tokens.addAll(l);
                tokens.addAll(expandMacro(macroName.getValue()));
                continue;
            }

            if (token.getType() == TokenType.MACRO) {
                Token t = nextToken();
                if (t.getType() == TokenType.DELETE) {
                    Token name = nextToken();
                    if (name.getType() != TokenType.ID)
                        throw new TokenizingError("Illegal macro name: token '" + name.getType() + "'");
                    if (!macros.containsKey(name.getValue()))
                        throw new TokenizingError("Cannot find macro '" + name.getValue() + "'");
                    macros.remove(name.getValue());
                    continue;
                }
                if (t.getType() != TokenType.ID)
                    throw new TokenizingError("Illegal macro syntax: \nmacro " + t.getValue());
                String macroName = t.getValue();
                if (macros.containsKey(macroName))
                    throw new TokenizingError("Macro '" + macroName + "' already exists");
                List<Token> macroBody = new ArrayList<>();

                TokenType opening = nextToken().getType();

                if (opening == TokenType.ASSIGN) {
                    Token current;
                    while ((current = nextToken()).getType() != TokenType.STMT_END) {
                        if (current.getType() == TokenType.BACK_SLASH)
                            macroBody.add(nextToken());
                        else
                            macroBody.add(current);
                    }
                } else if (opening == TokenType.OPEN_BLOCK) {
                    Token current;
                    while ((current = nextToken()).getType() != TokenType.CLOSE_BLOCK) {
                        if (current.getType() == TokenType.EOF)
                            throw new TokenizingError("Cannot find macro body closing");

                        if (current.getType() == TokenType.BACK_SLASH)
                            macroBody.add(nextToken());
                        else
                            macroBody.add(current);
                    }
                } else
                    throw new TokenizingError("Illegal macro declaration syntax:\nmacro " + macroName + " " + opening);
                macros.put(macroName, macroBody);
            } else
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
