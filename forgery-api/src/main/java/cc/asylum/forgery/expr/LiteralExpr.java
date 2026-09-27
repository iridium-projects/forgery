package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record LiteralExpr(TypeRef type, Object value, boolean textBlock) implements Expr {

  public LiteralExpr(final TypeRef type, final Object value) {
    this(type, value, false);
  }

  public LiteralExpr {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(value, "value");
  }
}
