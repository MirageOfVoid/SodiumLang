package net.sodm.util.value;

public interface IterableValue extends Value {
    int size();
    Value get(int index);
}
