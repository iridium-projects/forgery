package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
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
