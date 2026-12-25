package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;

/**
 * A {@code return} statement, optionally returning a value.
 *
 * @param value the returned expression, or {@code null} for a bare return
 */
public record ReturnStmt(Expr value) implements Stmt {
}
