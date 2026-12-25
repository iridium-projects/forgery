package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.Objects;

/**
 * A {@code throw} statement.
 *
 * @param value the thrown expression
 */
public record ThrowStmt(Expr value) implements Stmt {

  /** Canonical constructor; validates the thrown value. */
  public ThrowStmt {
    Objects.requireNonNull(value, "value");
  }
}
