package net.sodm.lib.function;

import net.sodm.util.type.Type;

import java.util.List;

public record FunctionSignature(String name, List<FunctionParameter> parameters, Type returnType, boolean noneable) {
    public static String hashableString(FunctionSignature input) {
        return input.name + "(" + input.parameters.stream().map(param -> param.getType().typeName()).toList() + ")";
    }

    public static String hashableString(String name, List<Type> args) {
        return name + "(" + args.stream().map(Type::typeName).toList() + ")";
    }
}
