package net.sodm.lexer;

import net.sodm.SodiumLang;
import net.sodm.util.Interpreter;
import net.sodm.util.token.Token;
import net.sodm.util.token.TokenType;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class Preprocessor {
    public static List<Token> apply(List<Token> input, String fileName) {
        return new Preprocessor(input, fileName).apply();
    }

    private final String fileName;
    private final List<Token> input;
    private int pos = 0;

    private final Deque<Map<String, Macro>> scopes;
    private final Set<String> activeMacros = new HashSet<>();

    public Preprocessor(List<Token> input, String fileName) {
        this.input = input;
        this.scopes = new ArrayDeque<>();
        this.fileName = fileName;
        Map<String, Macro> predefinedMacros = new HashMap<>();

        predefinedMacros.put("filename", new Macro(List.of(new Token(0, 0, fileName, TokenType.STR_LIT)), List.of(), true));
        predefinedMacros.put("ln", new Macro(List.of(new Token(0, 0, "\n", TokenType.STR_LIT)), List.of(), true));
        predefinedMacros.put("stringify", new Macro(
                List.of(
                        new Token(0, 0, TokenType.HASH),
                        new Token(0, 0, TokenType.MINUS),
                        new Token(0, 0, "tokens", TokenType.ID)
                ),
                List.of("tokens"), true
        ));

        scopes.push(predefinedMacros);
    }

    private Preprocessor(List<Token> input, Deque<Map<String, Macro>> scopes, String fileName) {
        this.input = input;
        this.scopes = scopes;
        this.fileName = fileName;
    }

    private List<Token> apply() {
        List<Token> result = new ArrayList<>();
        while (pos < input.size()) {
            Token token = peek();
            if (token.getType() == TokenType.HASH) {
                result.addAll(parseDirective());
            } else {
                pos++;
                result.add(token);
            }
        }
        return result;
    }

    private List<Token> parseDirective() {
        consume(TokenType.HASH);
        Token token = peek();
        return switch (token.getType()) {
            case MACRO -> defineMacro();
            case DELETE -> deleteMacro();
            case MINUS -> stringifyMacro();
            case ID -> expandMacro();
            case INCLUDE -> includeFile();
            case null, default -> throw new TokenizingError("Illegal token after '#': " + token.getType());
        };
    }

    private List<Token> stringifyMacro() {
        consume(TokenType.MINUS);
        List<Token> tokens = expandMacro();
        StringBuilder result = new StringBuilder();
        for (Token token : tokens)
            result.append(token.getValue());
        return List.of(new Token(0, 0, result.toString(), TokenType.STR_LIT));
    }

    private List<Token> includeFile() {
        consume(TokenType.INCLUDE);
        String path = SodiumLang.WORK_DIRECTORY + "\\" + consume(TokenType.STR_LIT).getValue().replace("/", "\\");
        try {
            Path path1 = Paths.get(path);
            if (path1.getFileName().toString().equals(fileName))
                throw new TokenizingError("Cannot include self file '" + fileName + "'");
            if (!path1.getFileName().toString().endsWith(".sodm"))
                throw new TokenizingError("Cannot include non '.sodm' file: " + path1);
            List<String> code = Interpreter.read(path1);
            List<Token> tokens = Lexer.tokenize(code, fileName);
            if (tokens.removeLast().getType() != TokenType.EOF)
                throw new TokenizingError("File '%s' does not ends with eof token");
            return tokens;
        } catch (IOException e) {
            throw new TokenizingError("Cannot include file '%s'".formatted(path));
        }
    }

    private List<Token> expandMacro() {
        String name = consume(TokenType.ID).getValue();
        Macro macro = get(name);
        if (macro == null)
            throw new TokenizingError("Cannot find macro '" + name + "'");

        if (!activeMacros.add(name))
            throw new TokenizingError("Cyclic macro '%s' call detected".formatted(name));

        try {
            List<List<Token>> args = parseArguments();
            if (args.size() != macro.getArgs().size())
                throw new TokenizingError("Too many or too less arguments count for macro '%s': %s expected, %s found".formatted(name, macro.getArgs().size(), args.size()));

            Map<String, Macro> scope = new HashMap<>();
            for (int i = 0; i < macro.getArgs().size(); i++) {
                scope.put(macro.getArgs().get(i), new Macro(args.get(i), List.of()));
            }
            scopes.push(scope);
            try {
                return new Preprocessor(macro.getBody(), scopes, fileName).apply();
            } finally {
                scopes.pop();
            }
        } finally {
            activeMacros.remove(name);
        }
    }

    private List<List<Token>> parseArguments() {
        List<List<Token>> args = new ArrayList<>();
        if (match(TokenType.OPEN_PAREN)) {
            List<Token> currentArg = new ArrayList<>();
            int parenDepth = 1;
            while (parenDepth > 0) {
                Token current = read();
                if (current.getType() == TokenType.OPEN_PAREN) {
                    parenDepth++;
                    currentArg.add(current);
                } else if (current.getType() == TokenType.CLOSE_PAREN) {
                    parenDepth--;
                    if (parenDepth > 0) {
                        currentArg.add(current);
                    } else {
                        if (!currentArg.isEmpty())
                            args.add(currentArg);
                    }
                } else if (current.getType() == TokenType.SEMICOLON && parenDepth == 1) {
                    args.add(currentArg);
                    currentArg = new ArrayList<>();
                } else if (current.getType() == TokenType.EOF) {
                    throw new TokenizingError("Unexpected end of file (eof token)");
                } else {
                    currentArg.add(current);
                }
            }
        }
        return args;
    }

    private boolean exists(String name) {
        for (Map<String, Macro> map : scopes) {
            if (map.containsKey(name))
                return true;
        }
        return false;
    }

    private Macro get(String name) {
        for (Map<String, Macro> map : scopes) {
            Macro macro = map.get(name);
            if (macro != null)
                return macro;
        }
        return null;
    }

    private List<Token> deleteMacro() {
        consume(TokenType.DELETE);
        String name = consume(TokenType.ID).getValue();
        for (Map<String, Macro> map : scopes) {
            Macro macro = map.get(name);
            if (macro == null)
                continue;
            if (macro.isPredefined())
                throw new TokenizingError("Cannot delete predefined macro '" + name + "'");

            map.remove(name);
            return List.of();
        }
        throw new TokenizingError("Cannot find macro '" + name + "'");
    }

    private List<Token> defineMacro() {
        consume(TokenType.MACRO);
        String name = consume(TokenType.ID).getValue();
        if (exists(name))
            throw new TokenizingError("Macro '" + name + "' already exists");

        List<String> args = new ArrayList<>();
        if (match(TokenType.OPEN_PAREN)) {
            if (!match(TokenType.CLOSE_PAREN)) {
                do {
                    String arg = consume(TokenType.ID).getValue();
                    if (args.contains(arg))
                        throw new TokenizingError("Argument '%s' duplicating in macro '%s'".formatted(arg, name));
                    args.add(arg);
                } while (match(TokenType.SEMICOLON));
                consume(TokenType.CLOSE_PAREN);
            }
        }

        List<Token> body = new ArrayList<>();
        if (match(TokenType.ASSIGN)) {
            while (!match(TokenType.STMT_END)) {
                if (match(TokenType.EOF))
                    throw new TokenizingError("Unexpected end of file (eof token)");
                body.add(read());
            }
        } else if (match(TokenType.OPEN_BLOCK)) {
            int blockDepth = 0;
            while (true) {
                Token current = peek();
                if (current.getType() == TokenType.EOF) {
                    throw new TokenizingError("Unexpected end of file (eof token)");
                } else if (current.getType() == TokenType.OPEN_BLOCK) {
                    blockDepth++;
                } else if (current.getType() == TokenType.CLOSE_BLOCK) {
                    if (blockDepth == 0) {
                        pos++;
                        break;
                    }
                    blockDepth--;
                }
                pos++;
                body.add(current);
            }
        } else if (peek().getType() != TokenType.STMT_END) {
            Token token = peek();
            throw new TokenizingError("Unexpected token type '%s' at line %s pos %s".formatted(token.getType(), token.getLine(), token.getPos()));
        }

        scopes.peek().put(name, new Macro(body, args));
        return List.of();
    }

    private Token read() {
        Token token = peek();
        pos++;
        return token;
    }
    private Token peek() {
        if (pos < 0)
            throw new RuntimeException("Cannot peek token, macro processor is at the beginning");
        if (pos >= input.size())
            return input.getLast();
        return input.get(pos);
    }
    private Token consume(TokenType tokenType) {
        Token token = peek();
        if (token.getType() != tokenType)
            throw new TokenizingError("Illegal token type '%s' at line %s pos %s: %s expected".formatted(token.getType(), token.getLine(), token.getPos(), tokenType));
        pos++;
        return token;
    }
    private boolean match(TokenType tokenType) {
        if (peek().getType() == tokenType) {
            pos++;
            return true;
        }
        return false;
    }
}
