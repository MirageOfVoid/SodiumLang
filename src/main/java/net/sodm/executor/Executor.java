package net.sodm.executor;

import net.sodm.lib.function.FunctionBody;
import net.sodm.lib.function.FunctionParameter;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.statement.GetTypeNameExpression;
import net.sodm.util.ast.expression.*;
import net.sodm.util.ast.statement.*;
import net.sodm.util.type.PrimitiveType;
import net.sodm.util.value.ArrayValue;
import net.sodm.util.value.Value;
import net.sodm.util.value.primitives.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Executor implements AstVisitor<Value> {
    private final Map<String, Value> variables = new HashMap<>();
    private final Map<String, FunctionBody> functions = new HashMap<>();

    public static void execute(AstNode node) {
        node.accept(new Executor());
    }

    @Override
    public Value visit(ValueExpression node) {
        return node.getValue();
    }

    @Override
    public Value visit(UnaryExpression node) {
        Value value = node.getOperand().accept(this);
        return node.getData().apply(VoidValue.INSTANCE, value);
    }

    @Override
    public Value visit(BinaryExpression node) {
        Value left = node.getLeft().accept(this);
        Value right = node.getRight().accept(this);
        return node.getData().apply(left, right);
    }

    @Override
    public Value visit(TernaryExpression node) {
        BoolValue condition = (BoolValue) node.getCondition().accept(this);
        Value value1 = node.getExpr1().accept(this);
        Value value2 = node.getExpr2().accept(this);
        return condition.get() ? value1 : value2;
    }

    @Override
    public Value visit(IdentifierExpression node) {
        return variables.get(node.getName());
    }

    @Override
    public Value visit(GetTypeNameExpression node) {
        return new StringValue(node.getData().typeName());
    }

    @Override
    public Value visit(FileStatement node) {
        for (AstNode node1 : node.getStatements()) {
            if (node1 instanceof EmptyStatement)
                continue;
            node1.accept(this);
        }
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(BlockStatement node) {
        Map<String, Value> old = new HashMap<>();
        for (AstNode node1 : node.getStatements()) {
            if (node1 instanceof EmptyStatement)
                continue;
            if (node1 instanceof VarDeclarationStatement varDeclarationStatement) {
                Value value = variables.get(varDeclarationStatement.getName());
                if (value != null)
                    old.put(varDeclarationStatement.getName(), value);
            }
            node1.accept(this);
        }

        variables.putAll(old);
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(VarDeclarationStatement node) {
        variables.put(node.getName(), node.getValue().accept(this));
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(VarAssignmentStatement node) {
        Value value = node.getNewValue().accept(this);
        variables.put(node.getName(), value);
        return value;
    }

    @Override
    public Value visit(VarDeleteStatement node) {
        variables.remove(node.getName());
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(EmptyStatement node) {
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(PrintStatement node) {
        if (node.isLn())
            System.out.println(node.getValue().accept(this));
        else
            System.out.print(node.getValue().accept(this));
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(IfElseStatement node) {
        Value condition = node.getCondition().accept(this);
        if (condition instanceof NoneValue)
            throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(PrimitiveType.NONE, PrimitiveType.BOOL));

        if (((BoolValue) condition).get())
            node.getStatement1().accept(this);
        else if (node.getStatement2() != null)
            node.getStatement2().accept(this);

        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(ForLoopStatement node) {
        Value old = variables.get(node.getCounter().getName());
        node.getCounter().accept(this);
        while (true) {
            Value condition = node.getCondition().accept(this);
            if (condition instanceof NoneValue)
                throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(PrimitiveType.NONE, PrimitiveType.BOOL));
            if (!((BoolValue) condition).get())
                break;

            try {
                node.getIteration().accept(this);
            } catch (BreakStatement _) { break; } catch (ContinueStatement _) { }
            node.getIterationEnd().accept(this);
        }
        if (old != null)
            variables.put(node.getCounter().getName(), old);
        else
            variables.remove(node.getCounter().getName());
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(WhileLoopStatement node) {
        while (true) {
            Value condition = node.getCondition().accept(this);
            if (condition instanceof NoneValue)
                throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(PrimitiveType.NONE, PrimitiveType.BOOL));
            if (!((BoolValue) condition).get())
                break;
            try {
                node.getIteration().accept(this);
            } catch (BreakStatement _) { break; } catch (ContinueStatement _) {}
        }
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(BreakStatement node) {
        throw node;
    }

    @Override
    public Value visit(ContinueStatement node) {
        throw node;
    }

    @Override
    public Value visit(DoWhileLoopStatement node) {
        while (true) {
            Value condition = node.getCondition().accept(this);
            if (condition instanceof NoneValue)
                throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(PrimitiveType.NONE, PrimitiveType.BOOL));
            try {
                node.getIteration().accept(this);
            } catch (BreakStatement _) { break; } catch (ContinueStatement _) {}
            if (!((BoolValue) condition).get())
                break;
        }
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(ForeachLoopStatement node) {
        Value array = node.getArray().accept(this);
        Value old = variables.get(node.getIterator());
        if (!(array instanceof ArrayValue arrayValue))
            throw new ExecutionError("Array required, %s found".formatted(array.type()));
        for (int i = 0; i < arrayValue.size(); i++) {
            variables.put(node.getIterator(), arrayValue.get(i));
            try {
                node.getIteration().accept(this);
            } catch (BreakStatement _) { break; } catch (ContinueStatement _) {}
        }
        if (old != null)
            variables.put(node.getIterator(), old);
        else
            variables.remove(node.getIterator());
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(ArrayIndexAssignmentStatement node) {
        Value array = node.getArray().accept(this);
        Value index = node.getIndex().accept(this);
        Value value = node.getValue().accept(this);

        if (!(index instanceof IntValue intValue))
            throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(index.type(), PrimitiveType.INT));

        if (array instanceof ArrayValue arrayValue) {
            arrayValue.set(intValue.get(), value);
            return value;
        }
        throw new ExecutionError("Array required, %s found".formatted(array));
    }

    @Override
    public Value visit(FunctionDeclarationStatement node) {
        functions.put(node.getData(), new FunctionBody(node.getBody()));
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(ReturnStatement node) {
        throw node;
    }

    @Override
    public Value visit(FunctionalExpression node) {
        List<Value> values = node.getArguments().stream().map(arg -> arg.accept(this)).toList();
        List<FunctionParameter> params = node.getData().getFirst();
        Map<String, Value> old = new HashMap<>();
        for (int i = 0; i < values.size(); i++) {
            Value value = values.get(i);
            FunctionParameter parameter = params.get(i);
            Value oldValue = variables.get(parameter.getName());
            if (oldValue != null)
                old.put(parameter.getName(), oldValue);
            if (!parameter.isNoneable() && value instanceof NoneValue)
                throw new ExecutionError("Cannot use none value for present parameter " + parameter.getName());
            variables.put(params.get(i).getName(), values.get(i));
        }
        Value returnValue;
        try {
            functions.get(node.getData().getSecons()).getBody().accept(this);
            returnValue = VoidValue.INSTANCE;
        } catch (ReturnStatement returnStatement) {
            if (returnStatement.getValue() == null) {
                returnValue = VoidValue.INSTANCE;
            } else {
                Value value = returnStatement.getValue().accept(this);
                if (!node.getData().getThird() && value instanceof NoneValue) {
                    throw new ExecutionError("Cannot return none value from present function " + node.getName());
                }
                returnValue = value;
            }
        }

        for (FunctionParameter param : params) {
            variables.remove(param.getName());
        }
        variables.putAll(old);
        return returnValue;
    }

    @Override
    public Value visit(ArrayVarDeclStatement node) {
        Value value = node.getSize().accept(this);
        if (!(value instanceof IntValue size))
            throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(value.type(), PrimitiveType.INT));
        variables.put(node.getName(), new ArrayValue(node.getData(), size.get()));
        return VoidValue.INSTANCE;
    }

    @Override
    public Value visit(NewArrayExpression node) {
        return new ArrayValue(node.getData(), ((IntValue) node.getSize().accept(this)).get());
    }

    @Override
    public Value visit(CastedExpression node) {
        return null;
    }

    @Override
    public Value visit(FunctionRefExpression node) {
        throw new ExecutionError("Dangling function reference found");
    }

    @Override
    public Value visit(ParsedArrayExpression node) {
        List<Value> values = new ArrayList<>();
        for (AstNode value : node.getValues()) {
            values.add(value.accept(this));
        }
        ArrayValue array = new ArrayValue(node.getData(), values.size());
        for (int i = 0; i < values.size(); i++) {
            array.set(i, values.get(i));
        }
        return array;
    }

    @Override
    public Value visit(DoubleBangOperatorExpression node) {
        Value value = node.getValue().accept(this);
        if (value instanceof NoneValue)
            throw new ExecutionError("Unary operator '!!': none found");
        return value;
    }

    @Override
    public Value visit(GetArraySizeExpression node) {
        Value value = node.getExpr().accept(this);
        if (value instanceof ArrayValue array)
            return IntValue.of(array.size());
        throw new ExecutionError("Incompatible types: %s cannot be converted to array".formatted(value.type()));
    }

    @Override
    public Value visit(ArrayElementExpression node) {
        Value value = node.getArray().accept(this);
        Value index = node.getIndex().accept(this);
        if (!(index instanceof IntValue intValue))
            throw new ExecutionError("Incompatible types: %s cannot be converted to %s".formatted(index.type(), PrimitiveType.INT));
        if (value instanceof ArrayValue arrayValue) {
            return arrayValue.get(intValue.get());
        }
        throw new ExecutionError("Array required, " + value.type() + " found");
    }
}
