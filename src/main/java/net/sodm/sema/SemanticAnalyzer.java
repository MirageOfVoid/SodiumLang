package net.sodm.sema;

import net.sodm.lib.function.FunctionParameter;
import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.operator.Operator;
import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.primitive_operators.PrimitiveTypeOperators;
import net.sodm.lib.scope.Handler;
import net.sodm.lib.scope.Scope;
import net.sodm.lib.variable.VariableHeader;
import net.sodm.util.Triple;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.statement.GetTypeNameExpression;
import net.sodm.util.ast.expression.*;
import net.sodm.util.ast.statement.*;
import net.sodm.util.type.*;

import java.util.ArrayList;
import java.util.List;

public class SemanticAnalyzer implements AstVisitor<Type> {
    public static void accept(AstNode node) {
        node.accept(new SemanticAnalyzer());
    }

    private int loopDepth = 0;

    private final Scope.Stack stack = new Scope.Stack();

    @Override
    public Type visit(ValueExpression node) {
        return node.getValue().type();
    }

    @Override
    public Type visit(UnaryExpression node) {
        Type type = node.getOperand().accept(this);
        if (type == PrimitiveType.VOID || type == PrimitiveType.NONE)
            throw new SemanticError("%s not allowed for unary operator '%s'".formatted(type, node.getOperatorType())).at(node);

        if (type instanceof PrimitiveType) {
            Operator operator = PrimitiveTypeOperators.TYPE_OPERATOR_MAP.get(node.getOperatorType());
            if (operator.applies(PrimitiveType.VOID, type)) {
                node.setData(operator);
                if (node.getOperatorType().isLogical())
                    return PrimitiveType.BOOL;
                return type;
            }
            throw new SemanticError("(Operator cannot apply value) Bad operand type %s for unary operator '%s'".formatted(type, node.getOperatorType())).at(node);
        }
        throw new SemanticError("(Cannot find overloaded operator) Bad operand type %s for unary operator '%s'".formatted(type, node.getOperatorType())).at(node);

//        else
//            operator = Operators.from(node.getOperatorType(), PrimitiveType.VOID, type);

    }

    @Override
    public Type visit(BinaryExpression node) {
        Type left = node.getLeft().accept(this);
        Type right = node.getRight().accept(this);

//        if (left == PrimitiveType.VOID || left == PrimitiveType.NONE)
//            throw new SemanticError("%s not allowed for unary binary '%s'".formatted(left, node.getOperatorType()));
//        if (right == PrimitiveType.VOID || right == PrimitiveType.NONE)
//            throw new SemanticError("%s not allowed for unary binary '%s'".formatted(right, node.getOperatorType()));

        if (left == PrimitiveType.VOID || right == PrimitiveType.VOID)
            throw new SemanticError("%s not allowed for unary binary '%s'".formatted(PrimitiveType.VOID, node.getOperatorType())).at(node);

        if (node.getOperatorType() == OperatorType.EQUAL || node.getOperatorType() == OperatorType.NOT_EQUAL) {
            Operator operator = PrimitiveTypeOperators.TYPE_OPERATOR_MAP.get(node.getOperatorType());
            if (operator.applies(left, right)) {
                node.setData(operator);
                return PrimitiveType.BOOL;
            }
        }

        if (left instanceof PrimitiveType && right instanceof PrimitiveType) {
            Operator operator = PrimitiveTypeOperators.TYPE_OPERATOR_MAP.get(node.getOperatorType());
            if (operator.applies(left, right)) {
                node.setData(operator);
                if (node.getOperatorType().isLogical())
                    return PrimitiveType.BOOL;
                return left;
            }
            throw new SemanticError("Bad operand types for binary operator '%s': left: %s, right: %s",
                    node.getOperatorType(), left, right).at(node);
        }
        if ((left == ArrayType.STR || right == ArrayType.STR) && node.getOperatorType() == OperatorType.PLUS) {
            Operator operator = PrimitiveTypeOperators.PLUS;
            if (operator.applies(left, right)) {
                node.setData(operator);
                return ArrayType.STR;
            }
            throw new SemanticError("Bad operand types for binary operator '%s': left: %s, right: %s",
                    node.getOperatorType(), left, right).at(node);
        }

        throw new SemanticError("Cannot find overloading for binary operator '%s': left: %s, right: %s",
                node.getOperatorType(), left, right).at(node);
    }

    @Override
    public Type visit(TernaryExpression node) {
        Type condType = node.getCondition().accept(this);
        if (condType != PrimitiveType.BOOL)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", condType, PrimitiveType.BOOL).at(node);

        Type type1 = node.getExpr1().accept(this);
        Type type2 = node.getExpr2().accept(this);

        // todo: if type1.is_parent_of(type2) return type1;
        // todo: if type2.is_parent_of(type1) return type2;

        if (type1 == type2)
            return type1;

        throw new SemanticError("Incompatible types: %s cannot be converter to %s", type1, type2).at(node);
    }

    @Override
    public Type visit(IdentifierExpression node) {
        VariableHeader header = stack.peek().variables().get(node.getName());

        if (header == null)
            throw new SemanticError("Cannot find symbol: variable " + node.getName()).at(node);

        return header.type();
    }

    @Override
    public Type visit(GetTypeNameExpression node) {
        node.setData(node.getExpr().accept(this));
        return ArrayType.STR;
    }

    @Override
    public Type visit(GetArraySizeExpression node) {
        Type type = node.getExpr().accept(this);
        if (!(type instanceof ArrayType))
            throw new SemanticError("Incompatible types: %s cannot be converted to array", type).at(node);

        return PrimitiveType.INT;
    }

    @Override
    public Type visit(ArrayElementExpression node) {
        Type arrayType = node.getArray().accept(this);

        if (!(arrayType instanceof ArrayType array))
            throw new SemanticError("Cannot get array element: variable " + node.getArray() + " is " + arrayType + ", array required").at(node);

        Type type = node.getIndex().accept(this);
        if (type != PrimitiveType.INT)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", type, PrimitiveType.INT).at(node);

        return array.getElementType();
    }

    @Override
    public Type visit(FileStatement node) {
        for (AstNode stmt : node.getStatements()) {
            if (stmt instanceof EmptyStatement)
                continue;
            stmt.accept(this);
        }
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(BlockStatement node) {
        stack.push();
        for (AstNode stmt : node.getStatements()) {
            if (stmt instanceof EmptyStatement)
                continue;
            stmt.accept(this);
            // todo: if (function alive && stmt is not last) throw new SemanticError("Unreachable statement")
        }
        stack.pop();
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(VarDeclarationStatement node) {
        if (stack.peek().variables().map.containsKey(node.getName()))
            throw new SemanticError("Variable %s already exists in this scope", node.getName()).at(node);

        boolean noneable = node.isNoneable();
        boolean constant = node.isConstant();
        String name = node.getName();
        // Declared in code
        Type declared = parseType(node.getType());

        // Value expression type
        Type given = node.getValue().accept(this);

//        if (declared instanceof FunctionType declaredFuncType) {
//            if (!noneable && given == PrimitiveType.NONE)
//                throw new SemanticError("Cannot assign none value to present variable " + name);
//            if (given != PrimitiveType.FUNCTION_REF)
//                throw new SemanticError("Incompatible types: %s cannot be converted to function reference", given);
//             visitFuncRef0(new FunctionRefExpression(), declaredFuncType);
//        }

        if (declared == null) {
            if (given == PrimitiveType.NONE || given == PrimitiveType.VOID) {
                throw new SemanticError("Cannot infer type for variable %s: %s not allowed here", name, given).at(node);
            }
            stack.peek().variables().add(new VariableHeader(name, given, noneable, constant));
            node.setData(given);
            return PrimitiveType.VOID;
        }

        if (given == PrimitiveType.VOID)
            throw new SemanticError("Cannot assign value for variable %s: given value is void", name).at(node);

        if (!noneable && given == PrimitiveType.NONE)
            throw new SemanticError("Cannot assign none value for present variable " + name).at(node);

        if (given != PrimitiveType.NONE)
            if (!given.equals(declared))
                throw new SemanticError("Incompatible types: %s cannot be converted to %s", given, declared).at(node);


        node.setData(declared);
        stack.peek().variables().add(new VariableHeader(name, declared, noneable, constant));
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(VarAssignmentStatement node) {
        VariableHeader var = stack.peek().variables().get(node.getName());
        if (var == null)
            throw new SemanticError("Cannot find symbol: variable " + node.getName()).at(node);

        if (var.constant())
            throw new SemanticError("Cannot assign a value to constant " + node.getName()).at(node);

        Type newValueType = node.getNewValue().accept(this);
        if (newValueType == PrimitiveType.VOID)
            throw new SemanticError("Cannot assign value for variable %s: given value is void", node.getName()).at(node);

        if (newValueType == PrimitiveType.NONE) {
            if (var.noneable())
                return PrimitiveType.NONE;
            throw new SemanticError("Cannot assign none value for present variable " + node.getName()).at(node);
        }

        // todo: if not var.type().is_parent_of(newValueType) or newValueType != var.type()
        if (!newValueType.equals(var.type()))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", newValueType, var.type()).at(node);

        // todo: if var is dangling reference (thr)

        return newValueType;
    }

    @Override
    public Type visit(VarDeleteStatement node) {
        String name = node.getName();

        if (loopDepth != 0) {
            throw new SemanticError("Cannot delete variable %s inside loop", name).at(node);
        }

        Handler.DeleteResult result = stack.peek().variables().delete(name);

        if (result == Handler.DeleteResult.NOT_FOUND)
            throw new SemanticError("Cannot find symbol: variable " + name).at(node);
        if (result == Handler.DeleteResult.UNABLE)
            throw new SemanticError("Cannot delete constant " + name).at(node);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(EmptyStatement node) {
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(PrintStatement node) {
        if (node.getValue().accept(this) == PrimitiveType.VOID)
            throw new SemanticError("Cannot print void value").at(node);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(IfElseStatement node) {
        Type conditionType = node.getCondition().accept(this);
        if (conditionType != PrimitiveType.BOOL)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", conditionType, PrimitiveType.BOOL).at(node);

        if (node.getStatement1() instanceof VarDeclarationStatement || node.getStatement2() instanceof VarDeclarationStatement)
            throw new SemanticError("Illegal statement").at(node.getStatement1());

        functionAlive = true;
        node.getStatement1().accept(this);
        boolean alive1 = this.functionAlive;
        functionAlive = true;
        if (node.getStatement2() != null)
            node.getStatement2().accept(this);
        boolean alive2 = this.functionAlive;
        this.functionAlive = alive1 || alive2;

        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ForLoopStatement node) {
//        if (stack.peek().variables().map.containsKey(node.getCounter().getName()))
//            throw new SemanticError("Variable %s already exists in this scope",node.getCounter().getName());
        stack.push();
        node.getCounter().accept(this);
        Type conditionType = node.getCondition().accept(this);
        if (conditionType != PrimitiveType.BOOL)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", conditionType, PrimitiveType.BOOL).at(node);
        loopDepth++;

        node.getIteration().accept(this);
        node.getIterationEnd().accept(this);
        functionAlive = true;

        loopDepth--;
        stack.pop();
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(WhileLoopStatement node) {
        Type conditionType = node.getCondition().accept(this);
        if (conditionType != PrimitiveType.BOOL)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", conditionType, PrimitiveType.BOOL).at(node);
        loopDepth++;
        node.getIteration().accept(this);
        functionAlive = true;
        loopDepth--;
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(BreakStatement node) {
        if (loopDepth == 0)
            throw new SemanticError("Called break operator outside loop").at(node);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ContinueStatement node) {
        if (loopDepth == 0)
            throw new SemanticError("Called continue operator outside loop").at(node);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(DoWhileLoopStatement node) {
        Type conditionType = node.getCondition().accept(this);
        if (conditionType != PrimitiveType.BOOL)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", conditionType, PrimitiveType.BOOL).at(node);
        loopDepth++;
        node.getIteration().accept(this);
        loopDepth--;
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ForeachLoopStatement node) {
//        if (stack.peek().variables().map.containsKey(node.getIterator()))
//            throw new SemanticError("Variable %s already exists in this scope", node.getIterator()).atString(node);

        Type type = node.getArray().accept(this);
        if (!(type instanceof ArrayType arrayType))
            throw new SemanticError("Array required, %s found", type).at(node);

        this.stack.push();
        this.stack.peek().variables().add(new VariableHeader(node.getIterator(), arrayType.getElementType(), true, false));

        loopDepth++;
        node.getIteration().accept(this);
        loopDepth--;

        this.stack.pop();

        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ArrayIndexAssignmentStatement node) {
        Type arrayT = node.getArray().accept(this);
        if (!(arrayT instanceof ArrayType arrayType))
            throw new SemanticError("Array required, %s found", arrayT).at(node);
        Type indexType = node.getIndex().accept(this);
        if (indexType != PrimitiveType.INT)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", indexType, PrimitiveType.INT).at(node);
        Type valueType = node.getValue().accept(this);
        Type arrayElementType = arrayType.getElementType();
        if (valueType != arrayElementType && valueType != PrimitiveType.NONE)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", valueType, arrayElementType).at(node);
        return valueType;
    }

    private FunctionSignature currentFunction = null;
    private boolean functionAlive = false;

    @Override
    public Type visit(FunctionDeclarationStatement node) {
        List<FunctionParameter> parameters = node.getParameters()
                .stream()
                .map((header) -> {
                    Type type = parseType(header.getType());
                    if (type == null)
                        throw new SemanticError("Cannot infer parameter type").at(node);
                    return new FunctionParameter(header.getName(), type, header.isNoneable(), header.isConstant());
                })
                .toList();

        Type returnType = node.getReturnType() == null ? PrimitiveType.VOID : parseType(node.getReturnType());
        if (returnType == null)
            throw new SemanticError("Cannot infer return type for function " + node.getName()).at(node);
        FunctionSignature outer = currentFunction;
        currentFunction = new FunctionSignature(node.getName(), parameters, returnType, node.isNoneable());
        String hashableString = FunctionSignature.hashableString(currentFunction);
        if (stack.peek().functions().map.containsKey(hashableString))
            throw new SemanticError("Function " + node.getName() + " already exists in this scope");
        stack.peek().functions().add(hashableString, currentFunction);
        stack.push();
        functionAlive = true;

        parameters.forEach(parameter ->
                stack.peek().variables().add(new VariableHeader(parameter.getName(), parameter.getType(), parameter.isNoneable(), parameter.isConstant())));
        node.getBody().accept(this);

        if (returnType != PrimitiveType.VOID && functionAlive)
            throw new SemanticError("Cannot find return statement in function " + currentFunction.name()).at(node);

        stack.pop();
        currentFunction = outer;
        functionAlive = false;
        node.setData(hashableString);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ReturnStatement node) {
        if (currentFunction == null)
            throw new SemanticError("Called return operator outsize function").at(node);
        Type type = node.getValue() == null ? PrimitiveType.VOID : node.getValue().accept(this);
        if (type == PrimitiveType.NONE && !currentFunction.noneable())
            throw new SemanticError("Cannot return none value from present function " + currentFunction.name()).at(node);
        if (type != currentFunction.returnType() && (type != PrimitiveType.NONE && !currentFunction.noneable()))
            throw new SemanticError("Incompatible return type in function %s: %s cannot be converted to %s", currentFunction.name(), type, currentFunction.returnType())
                    .at(node);

        functionAlive = false;

        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(FunctionalExpression node) {
        List<Type> argumentTypes = new ArrayList<>();

        for (AstNode arg : node.getArguments()) {
            argumentTypes.add(arg.accept(this));
        }

        String hashableString = FunctionSignature.hashableString(node.getName(), argumentTypes);
        FunctionSignature signature = stack.peek().functions().get(hashableString);
        if (signature == null) {
            StringBuilder args = new StringBuilder();
            for (int i = 0; i < argumentTypes.size(); i++) {
                args.append(argumentTypes.get(i));
                if (i != argumentTypes.size() - 1)
                    args.append(", ");
            }
            throw new SemanticError("Cannot find symbol: function " + node.getName() + (args.isEmpty() ? "" : " for " + args)).at(node);
        }

        node.setData(new Triple<>(signature.parameters(), hashableString, signature.noneable()));
        return signature.returnType();
    }

    @Override
    public Type visit(ArrayVarDeclStatement node) {
        if (stack.peek().variables().map.containsKey(node.getName()))
            throw new SemanticError("Variable %s already exists in this scope", node.getName()).at(node);

        Type sizeType = node.getSize().accept(this);
        if (sizeType != PrimitiveType.INT)
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", sizeType, PrimitiveType.INT).at(node);

        Type type = parseType(node.getTypeId());
        if (!(type instanceof ArrayType arrayType))
            throw new SemanticError("Non-array array").at(node);

        if (arrayType.getElementType() == PrimitiveType.VOID)
            throw new SemanticError("Cannot create array of " + PrimitiveType.VOID);

        node.setData(arrayType);
        stack.peek().variables().add(new VariableHeader(node.getName(), type, false, node.isConstant()));
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(NewArrayExpression node) {
        Type type = node.getSize().accept(this);
        if (type != PrimitiveType.INT)
            throw new SemanticError("Illegal argument type in array constructor: %s cannot be converted to %s", type, PrimitiveType.INT).at(node);
        Type parsed = parseType(node.getTypeId());
        if (!(parsed instanceof ArrayType t))
            throw new SemanticError("Non-array array").at(node);
        node.setData(t);
        return t;
    }

    @Override
    public Type visit(CastedExpression node) {
        return parseType(node.getTargetType());
    }

    @Override
    public Type visit(FunctionRefExpression node) {
        return PrimitiveType.FUNCTION_REF;
    }

    @Override
    public Type visit(ParsedArrayExpression node) {
        Type type = node.getValues().getFirst().accept(this);
        if (type == PrimitiveType.VOID)
            throw new SemanticError("%s not allowed here:", PrimitiveType.VOID).at(node);
        for (int i = 1; i < node.getValues().size(); i++) {
            Type elementType = node.getValues().get(i).accept(this);
            if (!elementType.equals(type))
                throw new SemanticError("Incompatible types: %s cannot be converted to %s:", elementType, type).at(node);
        }
        ArrayType arrayType = ArrayType.of(type);
        node.setData(arrayType);
        return arrayType;
    }

    private void visitFuncRef0(FunctionRefExpression node, Type funcType) {
        if (!(funcType instanceof FunctionType functionType))
            throw new SemanticError("Function reference required, %s found", funcType);
        FunctionSignature functionSignature = stack.peek().functions().get(FunctionSignature.hashableString(node.getName(), functionType.getParameterTypes()));
        if (functionSignature == null || functionSignature.parameters().size() != functionType.getParameterTypes().size()) {
            List<Type> argumentTypes = functionType.getParameterTypes();
            StringBuilder args = new StringBuilder();
            for (int i = 0; i < argumentTypes.size(); i++) {
                args.append(argumentTypes.get(i));
                if (i != argumentTypes.size() - 1)
                    args.append(", ");
            }
            throw new SemanticError("Cannot find symbol: function " + node.getName() + (args.isEmpty() ? "" : " for " + args)).at(node);
        }
        node.setData(functionSignature);

    }

    private Type parseType(TypeId typeId) {
        return switch (typeId) {
            case null -> null;
            case TypeId.PrimitiveId primitiveId -> parsePrimitive(primitiveId);
            case TypeId.ClassId classId -> parseClass(classId);
            case TypeId.ArrayId arrayId -> parseArray(arrayId);
            case TypeId.FunctionTypeId functionTypeId -> parseFuncType(functionTypeId);
            default -> throw new IllegalStateException("Unexpected value: " + typeId);
        };
    }

    private Type parseFuncType(TypeId.FunctionTypeId functionTypeId) {
        List<Type> args = functionTypeId.getParamTypes().stream().map(this::parseType).toList();
        Type returnType = parseType(functionTypeId.getReturnType());
        return new FunctionType(args, returnType);
    }

    private Type parsePrimitive(TypeId.PrimitiveId primitiveId) {
        return switch (primitiveId.getTokenType()) {
            case INT -> PrimitiveType.INT;
            case FLOAT -> PrimitiveType.FLOAT;
            case BOOL -> PrimitiveType.BOOL;
            case CHAR -> PrimitiveType.CHAR;
            case VOID -> PrimitiveType.VOID;
            default -> throw new SemanticError("Illegal token '%s'", primitiveId.getTokenType());
        };
    }

    private Type parseClass(TypeId.ClassId classId) {
        throw new SemanticError("Classes unsupported");
    }

    private Type parseArray(TypeId.ArrayId arrayId) {
        return ArrayType.of(parseType(arrayId.getElementId()));
    }
}
