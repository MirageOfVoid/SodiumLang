package net.sodm.parser;

import net.sodm.lib.function.FunctionParameterHeader;
import net.sodm.lib.operator.OperatorType;
import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.statement.GetTypeNameExpression;
import net.sodm.util.ast.expression.*;
import net.sodm.util.ast.statement.*;
import net.sodm.util.token.Token;
import net.sodm.util.token.TokenStream;
import net.sodm.util.token.TokenType;
import net.sodm.util.type.TypeId;
import net.sodm.util.value.primitives.*;

import static net.sodm.util.token.TokenType.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

// todo: parse array element access
public class Parser {
    private final TokenStream input;
    private final int length;
    private int pos = 0;

    public static FileStatement parse(List<Token> input) {
        return new Parser(input).parse();
    }

    public Parser(List<Token> input) {
        this.input = new TokenStream(input);
        this.length = input.size();
    }

    public FileStatement parse() {
        List<AstNode> list = new ArrayList<>();
        while (!match(EOF)) {
            if (match(STMT_END))
                continue;

            list.add(statement());
            consume(STMT_END);
        }
        return new FileStatement(list);
    }

    public AstNode statement() {
        Token current = peek();
        TokenType t = current.getType();
        return switch (t) {
            case STMT_END, EMPTY_STMT -> emptyStmt(t);
            case VAR -> varDeclStmt(false);
            case CONST -> varDeclStmt(true);
            case DELETE -> varDeleteStmt();
            case PRINT -> printStmt(false);
            case PRINTLN -> printStmt(true);
            case IF -> ifElseStmt();
            case FOR -> forLoopStmt();
            case FOREACH -> foreachLoopStmt();
            case WHILE -> whileLoopStmt();
            case BREAK -> breakStmt();
            case CONTINUE -> continueStmt();
            case DO -> doWhileLoopStmt();
            case RETURN -> returnStmt();
            case YIELD -> yieldStmt();
            case FUNCTION -> functionDeclStmt();
            default -> expression();
        };
    }

    private AstNode yieldStmt() {
        consume(YIELD);
        AstNode value = expression();
        return new YieldStatement(value);
    }

    private AstNode returnStmt() {
        consume(RETURN);
        AstNode returnValue;
        if (match(STMT_END))
            returnValue = null;
        else
            returnValue = expression();
        return new ReturnStatement(returnValue);
    }

    private AstNode functionDeclStmt() {
        consume(FUNCTION);
        String name = consume(ID).getValue();
        consume(OPEN_PAREN);
        List<FunctionParameterHeader> params = new ArrayList<>();
        while (!match(CLOSE_PAREN)) {
            boolean constant = match(CONST);
            String param = consume(ID).getValue();
            consume(COLON);
            TypeId typeId = parseType();
            params.add(new FunctionParameterHeader(param, typeId, constant));
            if (peek().getType() != CLOSE_PAREN)
                consume(COMMA);
        }
        consume(COLON);
        TypeId returnTypeId;
        boolean noneable;
        if (match(VOID)) {
            returnTypeId = null;
            noneable = false;
        } else {
            returnTypeId = parseType();
            noneable = match(QUESTION);
        }
        AstNode body = blockStmt();
        return new FunctionDeclarationStatement(name, params, returnTypeId, noneable, (BlockExpression) body);
    }

    private AstNode foreachLoopStmt() {
        consume(FOREACH);
        String iterator = consume(ID).getValue();
        consume(IN);
        AstNode array = expression();
        AstNode iteration = statement();
        return new ForeachLoopStatement(iterator, array, iteration);
    }

    private AstNode doWhileLoopStmt() {
        consume(DO);
        AstNode iteration = statement();
        consume(WHILE);
        AstNode condition = expression();
        return new DoWhileLoopStatement(condition, iteration);
    }

    private AstNode continueStmt() {
        consume(CONTINUE);
        return ContinueStatement.INSTANCE;
    }

    private AstNode breakStmt() {
        consume(BREAK);
        return BreakStatement.INSTANCE;
    }

    private AstNode whileLoopStmt() {
        consume(WHILE);
        AstNode condition = expression();
        AstNode iteration = statement();
        return new WhileLoopStatement(condition, iteration);
    }

    private AstNode varDeleteStmt() {
        consume(DELETE);
        String name = consume(ID).getValue();
        return new VarDeleteStatement(name);
    }

    private AstNode emptyStmt(TokenType tokenType) {
        consume(tokenType);
        return EmptyStatement.INSTANCE;
    }

    private AstNode forLoopStmt() {
        consume(FOR);
        VarDeclarationStatement counter = (VarDeclarationStatement) varDecl0(false, true);
        consume(WHILE);
        AstNode condition = expression();
        if (match(COMMA)) {
            AstNode iterationEnd = assignment(true);
            AstNode iteration = statement();
            return new ForLoopStatement(counter, condition, iteration, iterationEnd);
        }
        AstNode iteration = statement();
        return new ForLoopStatement(counter, condition, iteration, EmptyStatement.INSTANCE);
    }

    private AstNode blockStmt() {
        consume(OPEN_BLOCK);
        match(STMT_END);
        List<AstNode> stmts = new ArrayList<>();
        while (!match(CLOSE_BLOCK)) {
            AstNode stmt = statement();
            if (stmt instanceof EmptyStatement)
                continue;
            stmts.add(stmt);
        }
        return new BlockExpression(stmts);
    }

    private AstNode ifElseStmt() {
        consume(IF);
        AstNode condition = expression();
        AstNode stmt1 = statement();
        if (match(ELSE)) {
            AstNode stmt2 = statement();
            return new IfElseStatement(condition, stmt1, stmt2);
        }
        return new IfElseStatement(condition, stmt1, null);
    }

    private AstNode printStmt(boolean ln) {
        consume(ln ? PRINTLN : PRINT);
        consume(OPEN_PAREN);
        AstNode value = expression();
        consume(CLOSE_PAREN);
        return new PrintStatement(value, ln);
    }

    private AstNode varDeclStmt(boolean constant) {
        consume(constant ? CONST : VAR);
        return varDecl0(constant, false);
    }

    private AstNode varDecl0(boolean c, boolean nonArray) {
        Token name = consume(ID);
        if (match(OPEN_BRACE)) {
            if (nonArray)
                throw new ParsingError("Cannot declare array variable: line %s pos %s".formatted(name.getLine(), name.getPos()));
            AstNode size = expression();
            consume(CLOSE_BRACE);
            consume(COLON);
            TypeId elementTypeId = parseType();
            return new ArrayVarDeclStatement(name.getValue(), size, elementTypeId, c);
        }

        TypeId typeId;
        if (match(COLON)) {
            typeId = parseType();
            if (typeId instanceof TypeId.PrimitiveId primitiveId && primitiveId.getTokenType() == VOID)
                throw new ParsingError("Cannot declare variable with type void");
        } else {
            typeId = null;
        }
        consume(ASSIGN);
        AstNode value = expression();

        return new VarDeclarationStatement(name.getValue(), typeId, c, value);
    }

    public CaseStatement caseStmt() {
        if (match(DEFAULT)) {
            consume(LEFT);
            return new CaseStatement(null, expression());
        }
        consume(CASE);
        Token token = peek();
        if (token.getType() == MATCH)
            throw new ParsingError("Cannot place match-case in case statement: line %s pos %s".formatted(token.getLine(), token.getPos()));
        AstNode condition = expression();
        consume(LEFT);
        AstNode value = expression();
        return new CaseStatement(condition, value);
    }

    public AstNode expression() {
        return assignment(false);
    }

    private static final Set<TokenType> ASSIGN_OPERATORS = Set.of(ASSIGN, PLUS_EQ, MINUS_EQ, MUL_EQ, DIV_EQ, MOD_EQ);
    private AstNode primary() {
        Token current = peek();

        if (current.getType() == OPEN_BLOCK)
            return blockStmt();
        if (match(INT_LIT))
            return new ValueExpression(IntValue.of(Long.parseLong(previous().getValue())));
        if (match(FLOAT_LIT))
            return new ValueExpression(new FloatValue(Float.parseFloat(previous().getValue())));
        if (match(TRUE))
            return new ValueExpression(BoolValue.TRUE);
        if (match(FALSE))
            return new ValueExpression(BoolValue.FALSE);
        if (match(CHAR_LIT))
            return new ValueExpression(new CharValue(previous().getValue().charAt(0)));
        if (match(STR_LIT))
            return new ValueExpression(new StringValue(previous().getValue()));
        if (match(NONE))
            return new ValueExpression(NoneValue.INSTANCE);
        if (match(OPEN_PAREN)) {
            AstNode expr = expression();
            if (peek().getType() == COMMA) {
                List<AstNode> values = new ArrayList<>();
                values.add(expr);
                while (match(COMMA)) values.add(expression());
                consume(CLOSE_PAREN);
                return new ParsedTupleExpression(values);
            }
            consume(CLOSE_PAREN, tok -> "Cannot find closing paren at line " + tok.getLine());
            return expr;
        }
        if (match(OPEN_BRACE)) {
            List<AstNode> values = new ArrayList<>();
            do values.add(expression());
            while (match(COMMA));
            consume(CLOSE_BRACE);
            return new ParsedArrayExpression(values);
        }
        if (match(FUNCTIONAL_OPERATOR)) {
            // todo: create git repo first
            return new FunctionRefExpression(consume(ID).getValue());
        }
        if (match(ID)) {
            return new IdentifierExpression(previous().getValue());
        }
        if (match(TYPENAME)) {
            consume(OPEN_PAREN);
            AstNode expr = expression();
            consume(CLOSE_PAREN);
            return new GetTypeNameExpression(expr);
        }
        if (match(SIZE)) {
            consume(OPEN_PAREN);
            AstNode expr = expression();
            consume(CLOSE_PAREN);
            return new GetSizeExpression(expr);
        }
        if (match(MATCH)) {
            AstNode input = expression();
            consume(OPEN_BLOCK);
            consume(STMT_END);
            List<CaseStatement> cases = new ArrayList<>();
            while (!match(CLOSE_BLOCK)) {
                if (match(EOF))
                    throw new ParsingError("Unexpected end of file (eof token), cannot find match-case block closing");
                cases.add(caseStmt());
                consume(STMT_END);
            }
            return new MatchCaseExpression(input, cases);
        }

        throw new ParsingError("Illegal start of expression ('%s' -token) at line %s pos %s".formatted(current.getType(), current.getLine(), current.getPos()));
    }

    private AstNode primaryPostfix() {
        AstNode expr = primary();

        while (true) {
            if (match(OPEN_PAREN)) {
                if (expr instanceof IdentifierExpression identifier) {
                    List<AstNode> arguments = new ArrayList<>();
                    if (!match(CLOSE_PAREN)) {
                        do {
                            arguments.add(expression());
                        } while (match(COMMA));
                        consume(CLOSE_PAREN);
                    }
                    expr = new FunctionalExpression(identifier.getName(), arguments);
                    // fixme
                } else throw new ParsingError("Function name required, found: \n" + expr);
            }
            else if (match(OPEN_BRACE)) {
                AstNode index = expression();
                consume(CLOSE_BRACE);
                if (match(ASSIGN)) {
                    AstNode value = expression();
                    return new ArrayIndexAssignmentStatement(expr, index, value);
                }
                expr = new ArrayElementExpression(expr, index);
            }
            else if (match(DOT)) {
                consume(OPEN_PAREN);
                AstNode index = expression();
                consume(CLOSE_PAREN);
                expr = new TupleElementExpression(expr, index);
            }
            else if (match(D_BANG)) {
                expr = new DoubleBangOperatorExpression(expr);
            }
            else break;
        }

        return expr;
    }

    private AstNode unary() {
        if (match(MINUS))
            return new UnaryExpression(primaryPostfix(), OperatorType.NEGATE);
        if (match(NOT))
            return new UnaryExpression(primaryPostfix(), OperatorType.NOT);
        return primaryPostfix();
    }

    private AstNode range() {
        AstNode expr = unary();
        if (match(RANGE)) {
            return new RangedTupleExpression(expr, unary());
        }
        return expr;
    }

    private AstNode multipl() {
        AstNode expr = range();
        while (true) {
            if (match(MUL))
                expr = new BinaryExpression(expr, range(), OperatorType.MUL);
            else if (match(DIV))
                expr = new BinaryExpression(expr, range(), OperatorType.DIV);
            else if (match(MOD))
                expr = new BinaryExpression(expr, range(), OperatorType.MOD);
            else break;
        }
        return expr;
    }

    private AstNode addition() {
        AstNode expr = multipl();
        while (true) {
            if (match(PLUS))
                expr = new BinaryExpression(expr, multipl(), OperatorType.PLUS);
            else if (match(MINUS))
                expr = new BinaryExpression(expr, multipl(), OperatorType.MINUS);
            else break;
        }
        return expr;
    }

    private AstNode logical() {
        AstNode expr = addition();
        if (match(LT))
            return new BinaryExpression(expr, addition(), OperatorType.LESS);
        if (match(LT_EQ))
            return new BinaryExpression(expr, addition(), OperatorType.LESS_EQUAL);
        if (match(GT))
            return new BinaryExpression(expr, addition(), OperatorType.GREATER);
        if (match(GT_EQ))
            return new BinaryExpression(expr, addition(), OperatorType.GREATER_EQUAL);
        return expr;
    }

    private AstNode equality() {
        AstNode expr = logical();
        while (true) {
            if (match(EQUAL)) {
                expr = new BinaryExpression(expr, logical(), OperatorType.EQUAL);
            }
            else if (match(NOT_EQUAL))
                expr = new BinaryExpression(expr, logical(), OperatorType.NOT_EQUAL);
            else break;
        }
        return expr;
    }

    private AstNode logAnd() {
        AstNode expr = equality();
        while (true) {
            if (match(LOG_AND) || match(AND))
                expr = new BinaryExpression(expr, equality(), OperatorType.AND);
            else break;
        }
        return expr;
    }

    private AstNode logOr() {
        AstNode expr = logAnd();
        while (true) {
            if (match(LOG_OR) || match(OR))
                expr = new BinaryExpression(expr, logAnd(), OperatorType.OR);
            else break;
        }
        return expr;
    }

    private AstNode noneCoalescing() {
        AstNode expr = logOr();
        if (match(D_QUESTION)) {
            AstNode expr1 = noneCoalescing();
            return new DoubleQuestOperatorExpression(expr, expr1);
        }
        return expr;
    }

    private AstNode ternary() {
        AstNode expr1 = noneCoalescing();
        if (match(IF)) {
            AstNode condition = noneCoalescing();
            consume(ELSE);
            AstNode expr2 = ternary();
            return new TernaryExpression(expr1, expr2, condition);
        }
        return expr1;
    }

    private AstNode assignment(boolean assignmentOnly) {
        AstNode target = ternary();
        Token operator = peek();
        TokenType operatorType = operator.getType();
        if (ASSIGN_OPERATORS.contains(operatorType)) {
            pos++;
            AstNode value = assignment(false);
            if (target instanceof IdentifierExpression var) {
                return switch (operatorType) {
                    case ASSIGN -> new VarAssignmentStatement(var.getName(), value);
                    case PLUS_EQ -> new VarAssignmentStatement(var.getName(), new BinaryExpression(var, value, OperatorType.PLUS));
                    case MINUS_EQ -> new VarAssignmentStatement(var.getName(), new BinaryExpression(var, value, OperatorType.MINUS));
                    case MUL_EQ -> new VarAssignmentStatement(var.getName(), new BinaryExpression(var, value, OperatorType.MUL));
                    case DIV_EQ -> new VarAssignmentStatement(var.getName(), new BinaryExpression(var, value, OperatorType.DIV));
                    case MOD_EQ -> new VarAssignmentStatement(var.getName(), new BinaryExpression(var, value, OperatorType.MOD));
                    default -> throw new ParsingError("");
                };
            }
            if (target instanceof ArrayElementExpression arrayElement) {
                return switch (operatorType) {
                    case ASSIGN -> new ArrayIndexAssignmentStatement(arrayElement, value);
                    case PLUS_EQ -> new ArrayIndexAssignmentStatement(arrayElement, new BinaryExpression(arrayElement, value, OperatorType.PLUS));
                    case MINUS_EQ -> new ArrayIndexAssignmentStatement(arrayElement, new BinaryExpression(arrayElement, value, OperatorType.MINUS));
                    case MUL_EQ -> new ArrayIndexAssignmentStatement(arrayElement, new BinaryExpression(arrayElement, value, OperatorType.MUL));
                    case DIV_EQ -> new ArrayIndexAssignmentStatement(arrayElement, new BinaryExpression(arrayElement, value, OperatorType.DIV));
                    case MOD_EQ -> new ArrayIndexAssignmentStatement(arrayElement, new BinaryExpression(arrayElement, value, OperatorType.MOD));
                    default -> throw new ParsingError("");
                };
            }
            throw new ParsingError("Illegal assignment format for operator '" + operatorType + "'");
        }
        if (assignmentOnly)
            throw new ParsingError("Illegal token '%s' at line %s pos %s".formatted(operatorType, operator.getLine(), operator.getPos()));
        return target;
    }

    private Token read() {
        Token token = peek();
        pos++;
        return token;
    }

    private Token peek(int i) {
        i += pos;

        if (i < 0)
            throw new ParsingError("Cannot peek token, parser is at the beginning");

        Token token = i >= length ? input.getLast() : input.at(i);

        if (token.getType() == INVALID_OP)
            throw new ParsingError("Invalid token type found at line %s pos %s".formatted(token.getLine(), token.getPos()));

        return token;
    }
    private Token peek() {
        if (pos < 0)
            throw new ParsingError("Cannot peek token, parser is at the beginning");

        Token token = pos >= length ? input.getLast() : input.at(pos);

        if (token.getType() == INVALID_OP)
            throw new ParsingError("Invalid token type '%s' found at line %s pos %s".formatted(token.getValue(), token.getLine(), token.getPos()));

        return token;
    }
    private Token next() {
        return peek(1);
    }
    private Token previous() {
        return peek(-1);
    }
    private boolean match(TokenType type) {
        if (peek().getType() == type) {
            pos++;
            return true;
        }
        return false;
    }
    private Token consume(TokenType type, Function<Token, String> error) {
        Token current = peek();
        if (current.getType() != type)
            throw new ParsingError(error.apply(current));
        pos++;
        return current;
    }
    private Token consume(TokenType type) {
        return consume(type, current -> "Unexpected token type '%s' at line %s pos %s: %s waited"
                .formatted(current.getType(), current.getLine(), current.getPos(), type));
    }
    private TypeId parseType() {
        Token token = read();
        if (token.getType() == VOID)
            return new TypeId.PrimitiveId(VOID);

        TypeId base = switch (token.getType()) {
            case INT, FLOAT, BOOL, CHAR, STR -> new TypeId.PrimitiveId(token.getType());
            case FUNCTION -> parseFuncType();
            default -> throw new ParsingError("Illegal token '%s' at line %s pos %s".formatted(token.getType(), token.getLine(), token.getPos()));
        };

        while (true) {
            if (match(QUESTION)) {
                base = new TypeId.NoneableId(base);
            }
            else if (match(OPEN_BRACE)) {
                consume(CLOSE_BRACE);
                base = new TypeId.ArrayId(base);
            }
            else if (match(OPEN_PAREN)) {
                consume(CLOSE_PAREN);
                base = new TypeId.TupleId(base);
            }
            else break;
        }

        return base;
    }

    private TypeId parseFuncType() {
        consume(LT);
        consume(OPEN_PAREN);
        List<TypeId> arguments = new ArrayList<>();
        if (!match(CLOSE_PAREN)) {
            do {
                arguments.add(parseType());
            } while (match(COMMA));
            consume(CLOSE_PAREN);
        }
        consume(COLON);
        TypeId returnType = parseType();
        consume(GT);

        return new TypeId.FunctionTypeId(arguments, returnType);
    }
}
