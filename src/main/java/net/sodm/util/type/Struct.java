package net.sodm.util.type;

import net.sodm.lib.function.Function;
import net.sodm.lib.variable.VariableHeader;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Struct implements Type {
    private final String name;
    private final Map<String, VariableHeader> fields;
    private final Map<String, List<Function>> methods;
    private final List<Function> constructors;

    public Struct(String name, Map<String, VariableHeader> fields, Map<String, List<Function>> methods, List<Function> constructors) {
        this.name = name;
        this.fields = fields;
        this.methods = methods;
        this.constructors = constructors;
    }

    public String getName() {
        return name;
    }

    public Map<String, VariableHeader> getFields() {
        return Collections.unmodifiableMap(fields);
    }

    public Map<String, List<Function>> getMethods() {
        return Collections.unmodifiableMap(methods);
    }

    public List<Function> getConstructors() {
        return constructors;
    }

    @Override
    public String typeName() {
        return name;
    }
}
