package net.sodm.util.token;

import java.util.HashMap;
import java.util.Map;

public class TokenRegistry {
    private TokenRegistry() { }

    private static final Map<String, TokenType> OPERATORS = new HashMap<>();
    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();

    private static boolean locked = false;

    public static void lock() {
        locked = true;
    }

    public static void registerOperator(String literal, TokenType type) {
        if (literal.length() > 2)
            throw new RuntimeException("Too long operator literal size: " + literal + "; max size: 2");
        if (!locked)
            OPERATORS.put(literal, type);
        else
            throw new RuntimeException("Token registry was locked");
    }

    public static void registerKeyword(String literal, TokenType type) {
        if (!locked)
            KEYWORDS.put(literal, type);
        else
            throw new RuntimeException("Token registry was locked");
    }

    public static boolean isOperator(String literal) {
        return OPERATORS.containsKey(literal);
    }

    public static boolean isKeyword(String literal) {
        return KEYWORDS.containsKey(literal);
    }

    public static TokenType getOperator(String literal) {
        return OPERATORS.get(literal);
    }

    public static TokenType getKeyword(String literal) {
        return KEYWORDS.get(literal);
    }
}
