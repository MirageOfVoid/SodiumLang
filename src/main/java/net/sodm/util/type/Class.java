package net.sodm.util.type;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.variable.VariableHeader;

import java.util.HashMap;
import java.util.Map;

public class Class implements Type {
    private final String name;
    private final Map<String, VariableHeader> fields;
    private final Map<String, FunctionSignature> methods;

    private boolean locked = false;

    public Class(String name) {
        this.name = name;
        this.fields = new HashMap<>();
        this.methods = new HashMap<>();
    }

    public void lock() {
        locked = true;
    }

    public void addField(VariableHeader field) {
        if (!locked)
            fields.put(field.name(), field);
    }

    public void addMethod(FunctionSignature method) {
        if (!locked)
            methods.put(method.name(), method);
    }

    public String getName() {
        return name;
    }

    public Map<String, VariableHeader> getFields() {
        return fields;
    }

    public Map<String, FunctionSignature> getMethods() {
        return methods;
    }

    @Override
    public String typeName() {
        return name;
    }
}
