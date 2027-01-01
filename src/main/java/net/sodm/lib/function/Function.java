package net.sodm.lib.function;

import net.sodm.util.ast.expression.BlockExpression;
import net.sodm.util.type.Type;

import java.util.List;

public record Function(String name, List<FunctionParameter> parameters, Type returnType, BlockExpression body) {
}
