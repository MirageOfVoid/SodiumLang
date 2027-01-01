package net.sodm.sema;

import net.sodm.lib.function.FunctionParameter;
import net.sodm.lib.function.FunctionSignature;
import net.sodm.lib.operator.Operator;
import net.sodm.lib.operator.OperatorType;
import net.sodm.lib.operator.primitive_operators.PrimitiveTypeOperators;
import net.sodm.lib.scope.Scope;
import net.sodm.lib.scope.Stack;
import net.sodm.lib.variable.VariableHeader;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.statement.GetTypeNameExpression;
import net.sodm.util.ast.expression.*;
import net.sodm.util.ast.statement.*;
import net.sodm.util.type.*;
import net.sodm.util.type.Iterable;

import java.util.ArrayList;
import java.util.List;

public class SemanticAnalyzer implements AstVisitor<Type> {
    public static void accept(AstNode node) {
        node.accept(new SemanticAnalyzer());
    }

    public static void accept(List<FileStatement> files) {
        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        for (FileStatement file : files)
            file.accept(semanticAnalyzer);
    }

    private int loopDepth = 0;

    private final Stack stack = new Stack();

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

    }

    @Override
    public Type visit(BinaryExpression node) {
        Type left = node.getLeft().accept(this);
        Type right = node.getRight().accept(this);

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
        if ((left == PrimitiveType.STR || right == PrimitiveType.STR) && node.getOperatorType() == OperatorType.PLUS) {
            Operator operator = PrimitiveTypeOperators.PLUS;
            if (operator.applies(left, right)) {
                node.setData(operator);
                return PrimitiveType.STR;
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

        if (type1 == PrimitiveType.NONE && type2 != PrimitiveType.NONE) {
            return new Noneable(type2);
        }
        if (type2 == PrimitiveType.NONE && type1 != PrimitiveType.NONE) {
            return new Noneable(type1);
        }

        if (canConvert(type2, type1))
            return type1;

        throw new SemanticError("Incompatible types: %s cannot be converted to %s", type1, type2).at(node);
    }

    @Override
    public Type visit(IdentifierExpression node) {
        VariableHeader header = stack.getVariable(node.getName());

        if (header == null)
            throw new SemanticError("Cannot find symbol: variable " + node.getName()).at(node);

        return header.type();
    }

    @Override
    public Type visit(GetTypeNameExpression node) {
        node.setData(node.getExpr().accept(this));
        return PrimitiveType.STR;
    }

    @Override
    public Type visit(GetSizeExpression node) {
        Type type = node.getExpr().accept(this);
        if (type instanceof Noneable noneable)
            type = noneable.getInner();
        if (!(type instanceof Iterable) && type != PrimitiveType.STR)
            throw new SemanticError("Iterable value required, found %s", type).at(node);

        return PrimitiveType.INT;
    }

    @Override
    public Type visit(ArrayElementExpression node) {
        Type arrayType = node.getArray().accept(this);
        if (arrayType instanceof Noneable noneable)
            arrayType = noneable.getInner();
        if (!(arrayType instanceof ArrayType array))
            throw new SemanticError("Cannot get array element: variable " + node.getArray() + " is " + arrayType + ", array required").at(node);

        Type type = node.getIndex().accept(this);
        if (!canConvert(type, PrimitiveType.INT))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", type, PrimitiveType.INT).at(node);

        return array.getElementType();
    }

    @Override
    public Type visit(FileStatement node) {
        for (AstNode stmt : node.getStatements()) {
            stmt.accept(this);
        }
        return PrimitiveType.VOID;
    }

    private int blockDepth = 0;

    @Override
    public Type visit(BlockExpression node) {
        stack.push();
        blockDepth++;
        Type type = PrimitiveType.VOID;
        for (AstNode stmt : node.getStatements()) {
            if (stmt instanceof EmptyStatement)
                continue;
            if (stmt instanceof YieldStatement)
                type = stmt.accept(this);
            else
                stmt.accept(this);
            // todo: if (function alive && stmt is not last) throw new SemanticError("Unreachable statement")
        }
        blockDepth--;
        stack.pop();
        return type;
    }

    @Override
    public Type visit(YieldStatement node) {
        if (blockDepth < 1) {
            if (currentFunction != null) {
                throw new SemanticError("Called yield statement inside function %s body (did you mean 'return'?)", currentFunction.name()).at(node);
            }
            throw new SemanticError("Called yield statement outside block").at(node);
        }
        return node.getValue().accept(this);
    }

    @Override
    public Type visit(VarDeclarationStatement node) {
        if (stack.hasVariable(node.getName()))
            throw new SemanticError("Variable %s already exists in this scope", node.getName()).at(node);

        boolean constant = node.isConstant();
        String name = node.getName();

        Type declared = parseType(node.getType());
        Type given = node.getValue().accept(this);

        if (given == PrimitiveType.VOID)
            throw new SemanticError("Cannot declare variable " + name + " with void value").at(node);

        if (declared == null) {
            if (given == PrimitiveType.NONE)
                throw new SemanticError("Cannot infer type for variable %s: given value is none", name).at(node);
            declared = given;
        } else if (!canConvert(given, declared))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", given, declared).at(node);

        node.setData(declared);
        stack.addVariable(new VariableHeader(name, declared, constant));
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(VarAssignmentStatement node) {
        VariableHeader var = stack.getVariable(node.getName());
        if (var == null)
            throw new SemanticError("Cannot find symbol: variable " + node.getName()).at(node);

        if (var.constant())
            throw new SemanticError("Cannot assign a value to constant " + node.getName()).at(node);

        Type newValueType = node.getNewValue().accept(this);
        if (!canConvert(newValueType, var.type()))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", newValueType, var.type());

        return newValueType;
    }

    @Override
    public Type visit(VarDeleteStatement node) {
        String name = node.getName();

        if (loopDepth != 0) {
            throw new SemanticError("Cannot delete variable %s inside loop", name).at(node);
        }

        Scope.RemoveResult result = stack.removeVariable(name);

        if (result == Scope.RemoveResult.NOT_FOUND)
            throw new SemanticError("Cannot find symbol: variable " + name).at(node);
        if (result == Scope.RemoveResult.UNABLE)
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
        if (!canConvert(conditionType, PrimitiveType.BOOL))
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
        if (!canConvert(conditionType, PrimitiveType.BOOL))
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
        if (!canConvert(conditionType, PrimitiveType.BOOL))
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
        if (!canConvert(conditionType, PrimitiveType.BOOL))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", conditionType, PrimitiveType.BOOL).at(node);
        loopDepth++;
        node.getIteration().accept(this);
        loopDepth--;
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ForeachLoopStatement node) {
        if (stack.hasVariable(node.getIterator()))
            throw new SemanticError("Variable " + node.getIterator() + " already exists").at(node);
        Type type = node.getArray().accept(this);
        if (type instanceof Noneable noneable)
            type = noneable.getInner();
        if (!(type instanceof Iterable iterable) && type != PrimitiveType.STR)
            throw new SemanticError("Iterable value required, %s found", type).at(node);

        this.stack.push();
        this.stack.addVariable(new VariableHeader(node.getIterator(), type instanceof Iterable iterable ? iterable.getElementType() : PrimitiveType.CHAR, false));

        loopDepth++;
        node.getIteration().accept(this);
        loopDepth--;

        this.stack.pop();

        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ArrayIndexAssignmentStatement node) {
        Type arrayT = node.getArray().accept(this);
        if (arrayT instanceof Noneable noneable)
            arrayT = noneable.getInner();
        if (!(arrayT instanceof ArrayType arrayType))
            throw new SemanticError("Array required, %s found", arrayT).at(node);
        Type indexType = node.getIndex().accept(this);
        if (!canConvert(indexType, PrimitiveType.INT))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", indexType, PrimitiveType.INT).at(node);
        Type valueType = node.getValue().accept(this);
        Type arrayElementType = arrayType.getElementType();
        if (!canConvert(valueType, arrayElementType))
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
                    return new FunctionParameter(header.getName(), type, header.isConstant());
                })
                .toList();

        Type returnType = node.getReturnType() == null ? PrimitiveType.VOID : parseType(node.getReturnType());
        if (returnType == null)
            throw new SemanticError("Cannot infer return type for function " + node.getName()).at(node);
        FunctionSignature outer = currentFunction;
        currentFunction = new FunctionSignature(node.getName(), parameters, returnType, node);

        if (functionExists(currentFunction.name(), currentFunction.parameters().stream().map(FunctionParameter::getType).toList())) {
            throw new SemanticError("Function " + currentFunction.name() + " already exists");
        }

        stack.addFunction(currentFunction);
        stack.push();
        functionAlive = true;

        parameters.forEach(parameter ->
                stack.addVariable(new VariableHeader(parameter.getName(), parameter.getType(), parameter.isConstant())));

        blockDepth--;
        node.getBody().accept(this);
        blockDepth++;

        if (returnType != PrimitiveType.VOID && functionAlive)
            throw new SemanticError("Cannot find return statement in function " + currentFunction.name());

        stack.pop();
        currentFunction = outer;
        functionAlive = false;
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(ReturnStatement node) {
        if (currentFunction == null)
            throw new SemanticError("Called return operator outsize function (did you mean 'yield'?)").at(node);
        Type type = node.getValue() == null ? PrimitiveType.VOID : node.getValue().accept(this);
        if (type == PrimitiveType.VOID) {
          if (currentFunction.returnType() != PrimitiveType.VOID)
              throw new SemanticError("Incompatible types: tried to return void-value from function %s, %s waited", currentFunction.name(), currentFunction.returnType());
        } else if (!canConvert(type, currentFunction.returnType()))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", type, currentFunction.returnType()).at(node);

        functionAlive = false;
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(FunctionalExpression node) {
        List<Type> argumentTypes = new ArrayList<>();

        for (AstNode arg : node.getArguments()) {
            argumentTypes.add(arg.accept(this));
        }

        FunctionSignature signature = selectFuncOverloading(node.getName(), argumentTypes, null);
        if (signature == null) {
            StringBuilder args = new StringBuilder();
            for (int i = 0; i < argumentTypes.size(); i++) {
                args.append(argumentTypes.get(i));
                if (i != argumentTypes.size() - 1)
                    args.append(", ");
            }
            throw new SemanticError("Cannot find symbol: function " + node.getName() + (args.isEmpty() ? "" : " for " + args)).at(node);
        }

        node.setData(signature);
        return signature.returnType();
    }

    @Override
    public Type visit(ArrayVarDeclStatement node) {
        if (stack.hasVariable(node.getName()))
            throw new SemanticError("Variable %s already exists", node.getName()).at(node);

        Type sizeType = node.getSize().accept(this);
        if (!canConvert(sizeType, PrimitiveType.INT))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", sizeType, PrimitiveType.INT).at(node);

        Type type = parseType(node.getTypeId());
        if (!(type instanceof ArrayType arrayType))
            throw new SemanticError("Non-array array").at(node);

        if (arrayType.getElementType() == PrimitiveType.VOID)
            throw new SemanticError("Cannot create array of " + PrimitiveType.VOID);

        node.setData(arrayType);
        stack.addVariable(new VariableHeader(node.getName(), type, node.isConstant()));
        return PrimitiveType.VOID;
    }

    private Type currentSwitchInputType = null;
    private Type currentSwitchResultType = null;
    private boolean currentSwitchHasDefault = false;

    @Override
    public Type visit(CaseStatement node) {
        if (currentSwitchInputType == null)
            throw new SemanticError("Case statement called outside match-case").at(node);
        if (node.getCondition() == null) {
            if (currentSwitchHasDefault)
                throw new SemanticError("Current match-case already has default value");
            currentSwitchHasDefault = true;
        } else {
            Type conditionType = node.getCondition().accept(this);
            if (!canConvert(conditionType, currentSwitchInputType))
                throw new SemanticError("Incompatible types: %s cannot be converted to %s",  conditionType, currentSwitchInputType);
        }
        Type valueType = node.getValue().accept(this);
        if (currentSwitchResultType == null) {
            if (valueType == PrimitiveType.NONE || valueType == PrimitiveType.VOID)
                throw new SemanticError("Cannot infer match-case statement type: first case statement is " + valueType);
            currentSwitchResultType = valueType;
        } else if (!(currentSwitchResultType instanceof Noneable) && valueType == PrimitiveType.NONE) {
            currentSwitchResultType = new Noneable(currentSwitchResultType);
        }
        else if (!canConvert(valueType, currentSwitchResultType))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", valueType, currentSwitchResultType);
        return PrimitiveType.VOID;
    }

    @Override
    public Type visit(MatchCaseExpression node) {
        this.currentSwitchInputType = node.getInput().accept(this);
        this.currentSwitchHasDefault = false;
        for (CaseStatement caseStatement : node.getCases()) {
            caseStatement.accept(this);
        }
        if (currentSwitchResultType == null)
            throw new SemanticError("Cannot infer type for empty switch");
        if (!currentSwitchHasDefault)
            throw new SemanticError("Cannot find default case statement in match-case");
        Type type = currentSwitchResultType;
        currentSwitchResultType = null;
        currentSwitchInputType = null;
        return type;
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
            if (!canConvert(elementType, type))
                throw new SemanticError("Incompatible types: %s cannot be converted to %s:", elementType, type).at(node);
        }
        ArrayType arrayType = ArrayType.of(type);
        node.setData(arrayType);
        return arrayType;
    }

    @Override
    public Type visit(ParsedTupleExpression node) {
        Type type = node.getValues().getFirst().accept(this);
        if (type == PrimitiveType.VOID)
            throw new SemanticError("%s not allowed here").at(node);
        for (int i = 1; i < node.getValues().size(); i++) {
            Type elementType = node.getValues().get(i).accept(this);
            if (!canConvert(elementType, type))
                throw new SemanticError("Incompatible types: %s cannot be converted to %s", elementType, type).at(node);
        }
        TupleType tupleType = TupleType.of(type);
        node.setData(tupleType);
        return tupleType;
    }

    @Override
    public Type visit(TupleElementExpression node) {
        Type type = node.getTuple().accept(this);
        if (type instanceof Noneable n)
            type = n.getInner();
        if (!(type instanceof TupleType tupleType))
            throw new SemanticError("Tuple expected, %s found", type).at(node);
        Type indexType = node.getIndex().accept(this);
        if (!canConvert(indexType, PrimitiveType.INT))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", indexType, PrimitiveType.INT).at(node);
        return tupleType.getElementType();
    }

    @Override
    public Type visit(DoubleBangOperatorExpression node) {
        Type type = node.getValue().accept(this);
        if (type == PrimitiveType.VOID)
            throw new SemanticError("%s not allowed here", type).at(node);
        if (type == PrimitiveType.NONE)
            throw new SemanticError("Cannot apply value for unary operator '!!': value is always none");
        return unboxNoneable(type);
    }

    @Override
    public Type visit(DoubleQuestOperatorExpression node) {
        Type left = node.getLeft().accept(this);
        Type right = node.getRight().accept(this);

        if (left == PrimitiveType.VOID || right == PrimitiveType.VOID)
            throw new SemanticError("%s not allowed here", PrimitiveType.VOID).at(node);

        if (left == PrimitiveType.NONE)
            return right;

        if (left instanceof Noneable nl) {
            if (right instanceof Noneable nr) {
                if (!canConvert(nl.getInner(), nr.getInner()))
                    throw new SemanticError("Incompatible types: %s cannot be converted to %s", nl, nr).at(node);
                return nr;
            }
            if (right == PrimitiveType.NONE)
                return left;
            return right;
        }

        if (!canConvert(right, left))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", right, left).at(node);

        return left;

    }

    @Override
    public Type visit(RangedTupleExpression node) {
        Type min = node.getMin().accept(this);
        if (!(canConvert(min, PrimitiveType.INT)))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", min, PrimitiveType.INT).at(node);
        Type max = node.getMax().accept(this);
        if (!(canConvert(max, PrimitiveType.INT)))
            throw new SemanticError("Incompatible types: %s cannot be converted to %s", max, PrimitiveType.INT).at(node);
        return TupleType.of(PrimitiveType.INT);
    }

//    private void visitFuncRef0(FunctionRefExpression node, Type funcType) {
//        if (!(funcType instanceof FunctionType functionType))
//            throw new SemanticError("Function reference required, %s found", funcType);
//        FunctionSignature functionSignature = stack.peek().functions().get(FunctionSignature.hashableString(node.getName(), functionType.getParameterTypes()));
//        if (functionSignature == null || functionSignature.parameters().size() != functionType.getParameterTypes().size()) {
//            List<Type> argumentTypes = functionType.getParameterTypes();
//            StringBuilder args = new StringBuilder();
//            for (int i = 0; i < argumentTypes.size(); i++) {
//                args.append(argumentTypes.get(i));
//                if (i != argumentTypes.size() - 1)
//                    args.append(", ");
//            }
//            throw new SemanticError("Cannot find symbol: function " + node.getName() + (args.isEmpty() ? "" : " for " + args)).at(node);
//        }
//        node.setData(functionSignature);
//
//    }

    private Type unboxNoneable(Type type) {
        return type instanceof Noneable n ? n.getInner() : type;
    }

    private Type parseType(TypeId typeId) {
        return switch (typeId) {
            case null -> null;
            case TypeId.PrimitiveId primitiveId -> parsePrimitive(primitiveId);
            case TypeId.ArrayId arrayId -> parseArray(arrayId);
            case TypeId.TupleId tupleId -> parseTuple(tupleId);
            case TypeId.FunctionTypeId functionTypeId -> parseFuncType(functionTypeId);
            case TypeId.NoneableId noneableId -> parseNoneable(noneableId);
        };
    }

    private Type parseTuple(TypeId.TupleId tupleId) {
        return TupleType.of(parseType(tupleId.getElementType()));
    }

    private Type parseNoneable(TypeId.NoneableId noneableId) {
        Type inner = parseType(noneableId.getInner());
        if (inner instanceof Noneable n)
            throw new SemanticError("Cannot use <%s??> type", n.getInner());
        return new Noneable(parseType(noneableId.getInner()));
    }

    private Type parseFuncType(TypeId.FunctionTypeId functionTypeId) {
        throw new UnsupportedOperationException("Function references");
//        List<Type> args = functionTypeId.getParamTypes().stream().map(this::parseType).toList();
//        Type returnType = parseType(functionTypeId.getReturnType());
//        return new FunctionType(args, returnType);
    }

    private Type parsePrimitive(TypeId.PrimitiveId primitiveId) {
        return switch (primitiveId.getTokenType()) {
            case INT -> PrimitiveType.INT;
            case FLOAT -> PrimitiveType.FLOAT;
            case BOOL -> PrimitiveType.BOOL;
            case CHAR -> PrimitiveType.CHAR;
            case STR -> PrimitiveType.STR;
            case VOID -> PrimitiveType.VOID;
            default -> throw new SemanticError("Illegal token '%s'", primitiveId.getTokenType());
        };
    }

    private Type parseArray(TypeId.ArrayId arrayId) {
        return ArrayType.of(parseType(arrayId.getElementId()));
    }

    private boolean matchTypes(Type value, Type target) {
        if (value instanceof Noneable && target instanceof Noneable)
            return true;
        return value.equals(target);
    }

    private boolean canConvert(Type value, Type target) {
        if (target == PrimitiveType.VOID || value == PrimitiveType.VOID)
            return false;

        if (target instanceof Noneable nTarget) {
            if (value instanceof Noneable nValue)
                return canConvert(nValue.getInner(), nTarget.getInner());
            if (value == PrimitiveType.NONE) return true;
            return canConvert(value, nTarget.getInner());
        }

        return value.equals(target);
    }

    private boolean functionExists(String name, List<Type> input) {
        List<FunctionSignature> candidates = stack.getCandidateFunctions(name);
        if (candidates.isEmpty())
            return false;

        for (FunctionSignature candidate : candidates) {
            List<Type> candidateTypes = candidate.parameters().stream().map(FunctionParameter::getType).toList();
            if (candidateTypes.size() != input.size())
                continue;
            boolean matches = true;
            for (int i = 0; i < candidateTypes.size(); i++) {
                if (!matchTypes(input.get(i), candidateTypes.get(i))) {
                    matches = false;
                    break;
                }
            }
            if (matches)
                return true;
        }

        return false;
    }

    private FunctionSignature selectFuncOverloading(String name, List<FunctionParameter> parameters) {
        return selectFuncOverloading(name, parameters.stream().map(FunctionParameter::getType).toList(), null);
    }

    private FunctionSignature selectFuncOverloading(String name, List<Type> parameters, Void unused) {
        List<FunctionSignature> candidates = stack.getCandidateFunctions(name);
        if (candidates.isEmpty())
            return null;

        for (FunctionSignature candidate : candidates) {
            List<Type> types = candidate.parameters().stream().map(FunctionParameter::getType).toList();
            if (types.size() != parameters.size())
                continue;
            boolean matches = true;
            for (int i = 0; i < types.size(); i++) {
                if (!canConvert(parameters.get(i), types.get(i))) {
                    matches = false;
                    break;
                }
            }
            if (matches)
                return candidate;
        }

        return null;
    }
}
