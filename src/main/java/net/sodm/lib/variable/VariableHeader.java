package net.sodm.lib.variable;

import net.sodm.util.type.Type;

public record VariableHeader(String name, Type type, boolean noneable, boolean constant) {
}
