package net.sodm.util;

import net.sodm.executor.Executor;
import net.sodm.lexer.Lexer;
import net.sodm.lib.operator.primitive_operators.PrimitiveTypeOperators;
import net.sodm.parser.Parser;
import net.sodm.sema.SemanticAnalyzer;
import net.sodm.util.ast.AstNode;
import net.sodm.util.token.Token;
import net.sodm.util.token.TokenType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Interpreter {
    public static void run(Path path) throws Exception {
        TokenType.upload();
        PrimitiveTypeOperators.upload();

        List<String> code = read(path);
        List<Token> tokens = Lexer.tokenize(code, path.getFileName().toString());
        AstNode program = Parser.parse(tokens);
        SemanticAnalyzer.accept(program);
        Executor.execute(program);
    }

    public static List<String> read(Path path) throws IOException {
        return Files.readAllLines(path).stream().map(s -> s + '\n').toList();
    }
}
