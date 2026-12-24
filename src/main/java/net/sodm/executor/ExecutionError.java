package net.sodm.executor;

public class ExecutionError extends RuntimeException {
    public ExecutionError(String message) {
        super(message);
    }
}
