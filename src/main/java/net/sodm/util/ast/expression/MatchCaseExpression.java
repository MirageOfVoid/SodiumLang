package net.sodm.util.ast.expression;

import net.sodm.util.ast.AstNode;
import net.sodm.util.ast.AstVisitor;
import net.sodm.util.ast.statement.CaseStatement;

import java.util.List;

public class MatchCaseExpression implements AstNode {

    private final AstNode input;
    private final List<CaseStatement> cases;

    public MatchCaseExpression(AstNode input, List<CaseStatement> cases) {
        this.input = input;
        this.cases = cases;
    }

    public AstNode getInput() {
        return input;
    }

    public List<CaseStatement> getCases() {
        return cases;
    }

    @Override
    public <T> T accept(AstVisitor<T> visitor) {
        return visitor.visit(this);
    }

    @Override
    public String toString() {
        return "match " + input + " { ... }";
    }
}
