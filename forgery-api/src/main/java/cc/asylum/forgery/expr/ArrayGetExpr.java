package cc.asylum.forgery.expr;

import java.util.Objects;

public record ArrayGetExpr(Expr array, Expr index) implements Expr {

  public ArrayGetExpr {
    Objects.requireNonNull(array, "array");
    Objects.requireNonNull(index, "index");
  }
}
