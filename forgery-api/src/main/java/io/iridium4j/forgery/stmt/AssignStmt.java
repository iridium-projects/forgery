package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.Objects;

/**
 * An assignment statement, {@code target = value}.
 *
 * @param target the assignment target
 * @param value the assigned value
 */
public record AssignStmt(Expr target, Expr value) implements Stmt {

  /** Canonical constructor; validates both components. */
  public AssignStmt {
    Objects.requireNonNull(target, "target");
    Objects.requireNonNull(value, "value");
  }
}
