package net.sodm.lib.scope;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.variable.VariableHeader;

import java.util.HashMap;
import java.util.Map;

public abstract class Handler<T> {
    public final Map<String, T> map = new HashMap<>();
    protected final Scope sc;

    public Handler(Scope sc) {
        this.sc = sc;
    }

    public abstract void add(T t);
    public abstract void add(String s, T t);

    public abstract boolean exists(String s);
    public boolean has(String s) {
        return map.containsKey(s);
    }

    public enum DeleteResult {SUCCESS, NOT_FOUND, UNABLE}
    public abstract DeleteResult delete(String s);

    public abstract T get(String s);

    static class VarHandler extends Handler<VariableHeader> {
        public VarHandler(Scope sc) {
            super(sc);
        }

        @Override
        public void add(VariableHeader variableHeader) {
            this.map.put(variableHeader.name(), variableHeader);
        }

        @Override
        public void add(String s, VariableHeader variableHeader) {
            map.put(s, variableHeader);
        }

        @Override
        public boolean exists(String s) {
            Scope sc = this.sc;
            while (sc != null) {
                if (sc.variables.map.containsKey(s))
                    return true;
                sc = sc.parent;
            }
            return false;
        }

        @Override
        public DeleteResult delete(String s) {
            Scope sc = this.sc;
            while (sc != null) {
                if (sc.variables.map.containsKey(s)) {
                    if (sc.variables.map.get(s).constant())
                        return DeleteResult.UNABLE;
                    sc.variables.map.remove(s);
                    return DeleteResult.SUCCESS;
                }
                sc = sc.parent;
            }
            return DeleteResult.NOT_FOUND;
        }

        @Override
        public VariableHeader get(String s) {
            Scope sc = this.sc;
            while (sc != null) {
                if (sc.variables.map.containsKey(s))
                    return sc.variables.map.get(s);
                sc = sc.parent;
            }
            return null;
        }
    }

    static class FuncHandler extends Handler<FunctionSignature> {
        public FuncHandler(Scope sc) {
            super(sc);
        }

        @Override
        public void add(FunctionSignature functionSignature) {
            this.map.put(FunctionSignature.hashableString(functionSignature), functionSignature);
        }

        public void add(String hashableString, FunctionSignature signature) {
            map.put(hashableString, signature);
        }

        @Override
        public boolean exists(String s) {
            Scope sc = this.sc;
            while (sc != null) {
                if (sc.functions.map.containsKey(s))
                    return true;
                sc = sc.parent;
            }
            return false;
        }

        @Override
        public DeleteResult delete(String s) {
            return DeleteResult.UNABLE;
        }

        @Override
        public FunctionSignature get(String s) {
            Scope sc = this.sc;
            while (sc != null) {
                if (sc.functions.map.containsKey(s))
                    return sc.functions.map.get(s);
                sc = sc.parent;
            }
            return null;
        }
    }
}