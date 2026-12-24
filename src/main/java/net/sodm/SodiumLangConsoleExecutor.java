package net.sodm;

import net.sodm.executor.Executor;
import net.sodm.lexer.Lexer;
import net.sodm.parser.Parser;
import net.sodm.sema.SemanticAnalyzer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.token.Token;

import java.util.ArrayList;
import java.util.List;

public class SodiumLangConsoleExecutor {
    static void main() {
        List<String> strings = new ArrayList<>();
        while (true) {
            String line = IO.readln(">>> ");
            if (line == null) {
                System.err.println("Scanner exited");
                return;
            }
            if (line.equals("<exec>"))
                break;
            if (!line.isEmpty())
                strings.add(line + "\n");
        }

        List<Token> tokens = Lexer.tokenize(strings);
        AstNode program = Parser.parse(tokens);
        SemanticAnalyzer.accept(program);
        Executor.execute(program);
    }
}
