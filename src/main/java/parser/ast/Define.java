package parser.ast;

import java.util.List;
import lexer.token.Token;

public class Define extends Stmt {
    public final Token keyword;
    public final Token name;
    public final Expr value;

    public Define(Token keyword, Token name, Expr value) {
        this.keyword = keyword;
        this.name = name;
        this.value = value;
    }

    @Override
    public <R> R accept(Stmt.Visitor<R> v) {
        return v.visitDefine(this);
    }

    @Override
    public List<Node> getChildren() {
        return List.of(value);
    }
}
