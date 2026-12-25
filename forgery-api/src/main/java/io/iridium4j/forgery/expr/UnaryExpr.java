package io.iridium4j.forgery.expr;

import java.util.Objects;

/**
 * A unary operation expression such as {@code !operand}.
 *
 * @param op the operator
 * @param operand the operand
 */
public record UnaryExpr(UnaryOp op, Expr operand) implements Expr {

  /** Canonical constructor; validates the operator and operand. */
  public UnaryExpr {
    Objects.requireNonNull(op, "op");
    Objects.requireNonNull(operand, "operand");
  }
}
