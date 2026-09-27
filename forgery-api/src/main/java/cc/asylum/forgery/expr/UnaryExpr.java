package cc.asylum.forgery.expr;

import java.util.Objects;

public record UnaryExpr(UnaryOp op, Expr operand) implements Expr {

  public UnaryExpr {
    Objects.requireNonNull(op, "op");
    Objects.requireNonNull(operand, "operand");
  }
}
