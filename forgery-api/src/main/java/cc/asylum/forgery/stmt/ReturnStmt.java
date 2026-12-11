package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;

/**
 * A {@code return} statement, optionally returning a value.
 *
 * @param value the returned expression, or {@code null} for a bare return
 */
public record ReturnStmt(Expr value) implements Stmt {
}
