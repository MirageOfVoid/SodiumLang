package net.sodm.util;

public class Triple<F, S, T> {
    private final F first;
    private final S secons;
    private final T third;

    public Triple(F first, S secons, T third) {
        this.first = first;
        this.secons = secons;
        this.third = third;
    }

    public F getFirst() {
        return first;
    }

    public S getSecons() {
        return secons;
    }

    public T getThird() {
        return third;
    }
}
