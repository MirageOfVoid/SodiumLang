package net.sodm.lexer;

import net.sodm.util.token.Token;

import java.util.List;

public class Macro {
    private final List<Token> body;
    private final List<String> args;
    private final boolean predefined;

    public Macro(List<Token> body, List<String> args, boolean predefined) {
        this.body = body;
        this.args = args;
        this.predefined = predefined;
    }

    public Macro(List<Token> body, List<String> args) {
        this.body = body;
        this.args = args;
        this.predefined = false;
    }

    public boolean isPredefined() {
        return predefined;
    }

    public List<Token> getBody() {
        return body;
    }

    public List<String> getArgs() {
        return args;
    }
}
