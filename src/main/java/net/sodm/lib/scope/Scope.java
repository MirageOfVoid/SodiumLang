package net.sodm.lib.scope;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.variable.VariableHeader;

import java.util.ArrayDeque;
import java.util.Deque;

public class Scope {
    final Handler<VariableHeader> variables;
    final Handler<FunctionSignature> functions;

    final Scope parent;

    public Handler<VariableHeader> variables() {
        return variables;
    }
    public Handler<FunctionSignature> functions() {
        return functions;
    }

    public Scope(Scope parent) {
        this.variables = new Handler.VarHandler(this);
        this.functions = new Handler.FuncHandler(this);
        this.parent = parent;
    }

    public Scope() {
        this(null);
    }

    private Scope createChild() {
        return new Scope(this);
    }

    private static class Global extends Scope {
        Global() {
            super();
        }

        @Override
        public String toString() {
            return "global";
        }
    }

    public static class Stack {
        private final Deque<Scope> deque = new ArrayDeque<>();

        public Stack() {
            deque.push(new Global());
        }

        public Scope peek() {
            return deque.peek();
        }

        public void push() {
            deque.push(peek().createChild());
        }

        public void pop() {
            if (peek() instanceof Global)
                throw new RuntimeException("Cannot pop global scope");
            deque.pop();
        }
    }
}
