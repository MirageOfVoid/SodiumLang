package net.sodm.util.ast;

import net.sodm.util.ast.expression.*;
import net.sodm.util.ast.expression.BlockExpression;
import net.sodm.util.ast.statement.*;

public interface AstVisitor<T> {
    T visit(ValueExpression node);
    T visit(UnaryExpression node);
    T visit(BinaryExpression node);
    T visit(TernaryExpression node);
    T visit(IdentifierExpression node);
    T visit(GetTypeNameExpression node);
    T visit(GetSizeExpression node);
    T visit(ArrayElementExpression node);
    T visit(NewArrayExpression node);
    T visit(CastedExpression node);
    T visit(FunctionRefExpression node);
    T visit(ParsedArrayExpression node);
    T visit(ParsedTupleExpression node);
    T visit(TupleElementExpression node);
    T visit(DoubleBangOperatorExpression node);
    T visit(DoubleQuestOperatorExpression node);
    T visit(RangedTupleExpression node);

    T visit(FileStatement node);
    T visit(BlockExpression node);
    T visit(VarDeclarationStatement node);
    T visit(VarAssignmentStatement node);
    T visit(VarDeleteStatement node);
    T visit(EmptyStatement node);
    T visit(PrintStatement node);
    T visit(IfElseStatement node);
    T visit(ForLoopStatement node);
    T visit(WhileLoopStatement node);
    T visit(BreakStatement node);
    T visit(ContinueStatement node);
    T visit(DoWhileLoopStatement node);
    T visit(ForeachLoopStatement node);
    T visit(ArrayIndexAssignmentStatement node);
    T visit(FunctionDeclarationStatement node);
    T visit(ReturnStatement node);
    T visit(FunctionalExpression node);
    T visit(ArrayVarDeclStatement node);

    T visit(CaseStatement node);
    T visit(MatchCaseExpression node);

    T visit(YieldStatement node);
}
