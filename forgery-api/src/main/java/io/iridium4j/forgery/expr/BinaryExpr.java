package io.iridium4j.forgery.expr;

import java.util.Objects;

/**
 * A binary operation expression such as {@code left + right}.
 *
 * @param op the operator
 * @param left the left operand
 * @param right the right operand
 */
public record BinaryExpr(BinaryOp op, Expr left, Expr right) implements Expr {

  /** Canonical constructor; validates that no component is {@code null}. */
  public BinaryExpr {
    Objects.requireNonNull(op, "op");
    Objects.requireNonNull(left, "left");
    Objects.requireNonNull(right, "right");
  }
}
