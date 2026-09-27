package cc.asylum.forgery.expr;

import java.util.Objects;

public record TernaryExpr(Expr condition, Expr thenExpr, Expr elseExpr) implements Expr {

  public TernaryExpr {
    Objects.requireNonNull(condition, "condition");
    Objects.requireNonNull(thenExpr, "thenExpr");
    Objects.requireNonNull(elseExpr, "elseExpr");
  }
}
