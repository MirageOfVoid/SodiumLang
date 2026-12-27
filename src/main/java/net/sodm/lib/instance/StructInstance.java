package net.sodm.lib.instance;

import net.sodm.util.type.Struct;
import net.sodm.util.value.Value;

import java.util.Collections;
import java.util.Map;

public class StructInstance {
    private final Struct struct;
    private final Map<String, Value> fields;

    public StructInstance(Struct struct, Map<String, Value> fields) {
        this.struct = struct;
        this.fields = fields;
    }

    public Struct getType() {
        return struct;
    }

    public Map<String, Value> getFields() {
        return Collections.unmodifiableMap(fields);
    }
}
