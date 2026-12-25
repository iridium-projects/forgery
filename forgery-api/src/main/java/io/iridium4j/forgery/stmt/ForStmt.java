package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * A classic {@code for} loop with init, condition, update and body sections.
 *
 * @param init the immutable initializer statements
 * @param condition the loop condition, or {@code null} for an infinite loop
 * @param update the immutable update statements
 * @param body the immutable loop body
 */
public record ForStmt(List<Stmt> init, Expr condition, List<Stmt> update, List<Stmt> body) implements Stmt {

  /** Canonical constructor; copies the mutable lists to immutable ones. */
  public ForStmt {
    init = List.copyOf(Objects.requireNonNull(init, "init"));
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    update = List.copyOf(Objects.requireNonNull(update, "update"));
  }
}
