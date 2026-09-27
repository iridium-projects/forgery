package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record CastExpr(TypeRef type, Expr value) implements Expr {

  public CastExpr {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(value, "value");
  }
}
