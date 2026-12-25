package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.Objects;

/**
 * An expression used as a statement.
 *
 * @param expression the expression to evaluate
 */
public record ExprStmt(Expr expression) implements Stmt {

  /** Canonical constructor; validates the expression. */
  public ExprStmt {
    Objects.requireNonNull(expression, "expression");
  }
}
