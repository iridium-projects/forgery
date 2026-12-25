package io.iridium4j.forgery.expr;

import java.util.Objects;

/**
 * A string concatenation expression, {@code left + right}.
 *
 * @param left the left operand
 * @param right the right operand
 */
public record StringConcatExpr(Expr left, Expr right) implements Expr {

  /** Canonical constructor; validates both operands. */
  public StringConcatExpr {
    Objects.requireNonNull(left, "left");
    Objects.requireNonNull(right, "right");
  }
}
