package net.sodm.util.build;

import net.sodm.executor.Executor;
import net.sodm.lexer.Lexer;
import net.sodm.lib.operator.primitive_operators.PrimitiveTypeOperators;
import net.sodm.parser.Parser;
import net.sodm.sema.SemanticAnalyzer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.token.Token;
import net.sodm.util.token.TokenType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public interface Interpreter {

    void run() throws IOException;

    static Interpreter fromOps(OptionSet ops) {
        return () -> {
            throw new UnsupportedOperationException();
        };
    }

    static Interpreter fromSingle(Path path) {
        return () -> {
            TokenType.upload();
            PrimitiveTypeOperators.upload();

            List<String> code = Files.readAllLines(path).stream().map(s -> s + '\n').toList();
            List<Token> tokens = Lexer.tokenize(code);
            AstNode program = Parser.parse(tokens);
            SemanticAnalyzer.accept(program);
            Executor.execute(program);
        };
    }
}
