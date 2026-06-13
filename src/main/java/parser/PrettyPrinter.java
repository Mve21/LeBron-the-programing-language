package parser;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import parser.ast.*;

import java.util.List;

public class PrettyPrinter implements Stmt.Visitor<String> {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final ExprPrinter exprPrinter = new ExprPrinter();

    public String toJson(Program program) {
        return gson.toJson(program);
    }

    public String printAst(Program program) {
        StringBuilder sb = new StringBuilder();
        sb.append("Program\n");
        List<Node> top = program.getChildren();
        for (int i = 0; i < top.size(); i++) {
            printNode(top.get(i), "", sb, i == top.size() - 1);
        }
        return sb.toString();
    }

    private void printNode(Node node, String prefix, StringBuilder sb, boolean isLast) {
        if (node == null) return;

        String branch = isLast ? "└── " : "├── ";
        sb.append(prefix).append(branch);

        sb.append(node.getClass().getSimpleName());
        if (node instanceof Stmt s) {
            sb.append(s.accept(this));
        }

        sb.append("\n");

        List<Node> children = node.getChildren();
        if (children != null && !children.isEmpty()) {
            for (int i = 0; i < children.size(); i++) {
                boolean last = (i == children.size() - 1);
                String newPrefix = prefix + (isLast ? "    " : "│   ");
                printNode(children.get(i), newPrefix, sb, last);
            }
        }
    }

    @Override
    public String visitBlock(Block s) {
        return "";
    }

    @Override
    public String visitExprStmt(ExprStmt s) {
        return " expr=" + exprToString(s.expr);
    }

    @Override
    public String visitPrint(Print s) {
        return " expr=" + exprToString(s.expr);
    }

    @Override
    public String visitScan(Scan s) {
        return " target=" + exprToString(s.target);
    }

    @Override
    public String visitVarDecl(VarDecl s) {
        return " type=" + s.type.base;
    }

    @Override
    public String visitIf(If s) {
        return " condition=" + exprToString(s.condition);
    }

    @Override
    public String visitWhile(While s) {
        return " condition=" + exprToString(s.condition);
    }

    @Override
    public String visitFor(For s) {
        return " (for)";
    }

    @Override
    public String visitReturn(Return s) {
        return " value=" + exprToString(s.value);
    }

    @Override
    public String visitDefine(Define s) {
        return " name=" + s.name.lexeme + " value=" + exprToString(s.value);
    }

    @Override
    public String visitFunction(Function s) {
        StringBuilder sb = new StringBuilder();
        sb.append(" name=").append(s.name.lexeme);
        if (s.retType != null && s.retType.type != null) {
            sb.append(" retType=").append(s.retType.type.base);
        }
        return sb.toString();
    }

    private String exprToString(Expr e) {
        if (e == null) return "null";
        return e.accept(exprPrinter);
    }
}
