package io.iridium4j.forgery.expr;

import java.util.Objects;

/**
 * A conditional expression, {@code condition ? thenExpr : elseExpr}.
 *
 * @param condition the tested boolean expression
 * @param thenExpr the value when the condition is true
 * @param elseExpr the value when the condition is false
 */
public record TernaryExpr(Expr condition, Expr thenExpr, Expr elseExpr) implements Expr {

  /** Canonical constructor; validates all three components. */
  public TernaryExpr {
    Objects.requireNonNull(condition, "condition");
    Objects.requireNonNull(thenExpr, "thenExpr");
    Objects.requireNonNull(elseExpr, "elseExpr");
  }
}
