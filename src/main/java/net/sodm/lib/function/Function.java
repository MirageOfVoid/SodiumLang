package net.sodm.lib.function;

import net.sodm.util.ast.statement.BlockStatement;
import net.sodm.util.type.Type;

import java.util.List;

public record Function(String name, List<FunctionParameter> parameters, Type returnType, BlockStatement body) {
}
