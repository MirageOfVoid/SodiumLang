package net.sodm.lib.function;

import net.sodm.util.ast.statement.BlockStatement;

public class FunctionBody {
    private final BlockStatement body;

    public FunctionBody(BlockStatement body) {
        this.body = body;
    }

    public BlockStatement getBody() {
        return body;
    }
}
