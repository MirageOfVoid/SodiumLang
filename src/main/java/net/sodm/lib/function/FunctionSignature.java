package net.sodm.lib.function;

import net.sodm.util.ast.statement.FunctionDeclarationStatement;
import net.sodm.util.type.Type;

import java.util.List;

public record FunctionSignature(String name, List<FunctionParameter> parameters, Type returnType, FunctionDeclarationStatement declaration) {
}
