package net.sodm.lib.scope;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.variable.VariableHeader;

import java.util.*;

public class Stack {
    private static Deque<Scope> initStack() {
        Deque<Scope> stack = new ArrayDeque<>();
        stack.push(new Scope());
        return stack;
    }

    private final Deque<Scope> scopes = initStack();

    public Scope peek() {
        return scopes.getFirst();
    }

    public void push() {
        scopes.push(peek().createChild());
    }

    public void pop() {
        if (peek().global)
            throw new RuntimeException("Cannot pop global scope");
        scopes.pop();
    }

    public void addVariable(VariableHeader variableHeader) {
        peek().addVariable(variableHeader);
    }

    public boolean hasVariable(String name) {
        return peek().hasVariable(name);
    }

    public VariableHeader getVariable(String name) {
        return peek().getVariable(name);
    }

    public Scope.RemoveResult removeVariable(String name) {
        return peek().removeVariable(name);
    }

    public void addFunction(FunctionSignature signature) {
        peek().addFunction(signature);
    }

    public boolean hasCandidateFunctions(String name) {
        return peek().hasCandidateFunctions(name);
    }

    public List<FunctionSignature> getCandidateFunctions(String name) {
        return peek().getCandidateFunctions(name);
    }
}
