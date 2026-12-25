package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * A {@code while} loop.
 *
 * @param condition the loop condition
 * @param body the immutable loop body
 */
public record WhileStmt(Expr condition, List<Stmt> body) implements Stmt {

  /** Canonical constructor; validates the condition and copies the body. */
  public WhileStmt {
    Objects.requireNonNull(condition, "condition");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
