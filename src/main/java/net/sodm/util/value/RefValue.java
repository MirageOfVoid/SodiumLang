package net.sodm.util.value;

import net.sodm.util.type.Type;

public class RefValue implements Value {

    private final Type type;
    private final String target;

    public RefValue(Type type, String target) {
        this.type = type;
        this.target = target;
    }

    @Override
    public Type type() {
        return type;
    }

    public String getTarget() {
        return target;
    }
}
