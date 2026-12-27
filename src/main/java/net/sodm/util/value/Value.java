package net.sodm.util.value;

import net.sodm.util.type.Type;

public interface Value {
    Type type();

    default Value copy() {
        return this;
    }
}
