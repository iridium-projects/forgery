package cc.asylum.forgery.expr;

import java.util.Objects;

public record StringConcatExpr(Expr left, Expr right) implements Expr {

  public StringConcatExpr {
    Objects.requireNonNull(left, "left");
    Objects.requireNonNull(right, "right");
  }
}
