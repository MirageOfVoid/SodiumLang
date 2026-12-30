package net.sodm.util.token;

public enum TokenType {
    INT_LIT("<int>", Tag.SERVICE),
    FLOAT_LIT("<float>", Tag.SERVICE),
    CHAR_LIT("<char>", Tag.SERVICE),
    STR_LIT("<str>", Tag.SERVICE),

    NONE("none", Tag.KEYWORD),
    TRUE("true", Tag.KEYWORD),
    FALSE("false", Tag.KEYWORD),

    PLUS("+", Tag.OPERATOR),
    MINUS("-", Tag.OPERATOR),
    MUL("*", Tag.OPERATOR),
    DIV("/", Tag.OPERATOR),
    MOD("%", Tag.OPERATOR),
    NOT("!", Tag.OPERATOR),
    EQUAL("==", Tag.OPERATOR),
    NOT_EQUAL("!=", Tag.OPERATOR),
    GT(">", Tag.OPERATOR),
    GT_EQ(">=", Tag.OPERATOR),
    LT("<", Tag.OPERATOR),
    LT_EQ("<=", Tag.OPERATOR),
    LOG_AND("&&", Tag.OPERATOR),
    LOG_OR("||", Tag.OPERATOR),

    PLUS_EQ("+=", Tag.OPERATOR),
    MINUS_EQ("-=", Tag.OPERATOR),
    MUL_EQ("*=", Tag.OPERATOR),
    DIV_EQ("/=", Tag.OPERATOR),
    MOD_EQ("%=", Tag.OPERATOR),
    ASSIGN("=", Tag.OPERATOR),
    DOT(".", Tag.OPERATOR),
    RANGE("..", Tag.OPERATOR),
    COMMA(",", Tag.OPERATOR),
    COLON(":", Tag.OPERATOR),
    FUNCTIONAL_OPERATOR("::", Tag.OPERATOR),
//    AMP("&", Tag.OPERATOR),
    QUESTION("?", Tag.OPERATOR),
    D_QUESTION("??", Tag.OPERATOR),
    D_BANG("!!", Tag.OPERATOR),

    OPEN_PAREN("(", Tag.OPERATOR),
    CLOSE_PAREN(")", Tag.OPERATOR),
    OPEN_BRACE("[", Tag.OPERATOR),
    CLOSE_BRACE("]", Tag.OPERATOR),
    OPEN_BLOCK("{", Tag.OPERATOR),
    CLOSE_BLOCK("}", Tag.OPERATOR),

    EMPTY_STMT("...", Tag.SERVICE),

    IN("in", Tag.KEYWORD),
    OR("or", Tag.KEYWORD),
    AND("and", Tag.KEYWORD),

    STMT_END("<stmt_end>", Tag.SERVICE),
    ID("<id>", Tag.SERVICE),
    EOF("<eof>", Tag.SERVICE),
    INVALID_OP("<invalid>", Tag.SERVICE),

    INT("int", Tag.KEYWORD),
    FLOAT("float", Tag.KEYWORD),
    BOOL("bool", Tag.KEYWORD),
    CHAR("char", Tag.KEYWORD),
    STR("str", Tag.KEYWORD),
    VOID("void", Tag.KEYWORD),
    IF("if", Tag.KEYWORD),
    ELSE("else", Tag.KEYWORD),
    FOR("for", Tag.KEYWORD),
    FOREACH("foreach", Tag.KEYWORD),
    WHILE("while", Tag.KEYWORD),
    DO("do", Tag.KEYWORD),
    BREAK("break", Tag.KEYWORD),
    CONTINUE("continue", Tag.KEYWORD),
    VAR("var", Tag.KEYWORD),
    CONST("const", Tag.KEYWORD),
//    DECL("decl", Tag.KEYWORD),
//    REF("ref", Tag.KEYWORD),
//    STRUCT("struct", Tag.KEYWORD),
    FUNCTION("function", Tag.KEYWORD),
//    OPERATOR("operator", Tag.KEYWORD),
//    CONSTRUCTOR("constructor", Tag.KEYWORD),
    RETURN("return", Tag.KEYWORD),
//    NEW("new", Tag.KEYWORD),
//    STATIC("static", Tag.KEYWORD),
//    CAST("cast", Tag.KEYWORD),
//    USE("use", Tag.KEYWORD),
//    IMPORT("import", Tag.KEYWORD),
//    SELF("self", Tag.KEYWORD),
    DELETE("delete", Tag.KEYWORD),

    PRINT("print", Tag.KEYWORD),
    PRINTLN("println", Tag.KEYWORD),
    TYPENAME("typename", Tag.KEYWORD),
    SIZE("size", Tag.KEYWORD),
//    TYPEDEF("typedef", Tag.KEYWORD)

    MACRO("macro", Tag.KEYWORD),
    MACRO_EXPANSION("#", Tag.OPERATOR),
    BACK_SLASH("\\", Tag.OPERATOR)
    ;

    enum Tag {
        OPERATOR, KEYWORD, SERVICE
    }

    public static void upload() {
        TokenRegistry.lock();
    }

    final String s;

    TokenType(String s, Tag tag) {
        if (tag == Tag.OPERATOR) {
            TokenRegistry.registerOperator(s, this);
        }
        else if (tag == Tag.KEYWORD) {
            TokenRegistry.registerKeyword(s, this);
        }
        this.s = s;
    }

    @Override
    public String toString() {
        return s;
    }
}
