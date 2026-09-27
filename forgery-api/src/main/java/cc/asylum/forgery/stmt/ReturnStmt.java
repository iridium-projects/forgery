package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;

public record ReturnStmt(Expr value) implements Stmt {
}
