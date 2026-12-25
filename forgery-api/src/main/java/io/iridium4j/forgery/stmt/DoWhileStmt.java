package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * A {@code do-while} loop, executing the body at least once.
 *
 * @param body the immutable loop body
 * @param condition the loop condition
 */
public record DoWhileStmt(List<Stmt> body, Expr condition) implements Stmt {

  /** Canonical constructor; copies the body and validates the condition. */
  public DoWhileStmt {
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    Objects.requireNonNull(condition, "condition");
  }
}
