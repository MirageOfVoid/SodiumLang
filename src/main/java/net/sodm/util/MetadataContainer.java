package net.sodm.util;

public abstract class MetadataContainer<T> {
    protected MetadataContainer() { }

    private T data = null;

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
