package net.sodm.lib.scope;

import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.variable.VariableHeader;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class Scope {
    private final Map<String, VariableHeader> variables = new HashMap<>();
    private final Map<String, List<FunctionSignature>> functions = new HashMap<>();
    @Nullable
    private final Scope parent;
    final boolean global;

    public Scope(@Nullable Scope parent) {
        this.parent = parent;
        this.global = parent == null;
    }

    public Scope() {
        this(null);
    }

    Scope createChild() {
        return new Scope(this);
    }

    public void addVariable(VariableHeader variableHeader) {
        variables.put(variableHeader.name(), variableHeader);
    }

    public boolean hasVariable(String name) {
        Scope scope = this;
        while (scope != null) {
            if (scope.variables.containsKey(name))
                return true;
            scope = scope.parent;
        }
        return false;
    }

    public VariableHeader getVariable(String name) {
        Scope scope = this;
        while (scope != null) {
            VariableHeader variableHeader = scope.variables.get(name);
            if (variableHeader != null)
                return variableHeader;
            scope = scope.parent;
        }
        return null;
    }

    public enum RemoveResult {SUCCESS, NOT_FOUND, UNABLE}
    public RemoveResult removeVariable(String name) {
        Scope scope = this;
        while (scope != null) {
            VariableHeader variableHeader = scope.variables.get(name);
            if (variableHeader != null) {
                if (variableHeader.constant())
                    return RemoveResult.UNABLE;
                scope.variables.remove(name);
                return RemoveResult.SUCCESS;
            }
            scope = scope.parent;
        }
        return RemoveResult.NOT_FOUND;
    }

    public void addFunction(FunctionSignature signature) {
        List<FunctionSignature> overloads = functions.get(signature.name());
        if (overloads == null) {
            overloads = new ArrayList<>();
            overloads.add(signature);
            functions.put(signature.name(), overloads);
            return;
        }
        overloads.add(signature);
    }

    public boolean hasCandidateFunctions(String name) {
        Scope scope = this;
        while (scope != null) {
            if (scope.functions.containsKey(name))
                return true;
            scope = scope.parent;
        }
        return false;
    }

    public List<FunctionSignature> getCandidateFunctions(String name) {
        Scope scope = this;
        while (scope != null) {
            List<FunctionSignature> list = scope.functions.get(name);
            if (list != null)
                return Collections.unmodifiableList(list);
            scope = scope.parent;
        }
        return Collections.emptyList();
    }
}
