package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record ClassLitExpr(TypeRef type) implements Expr {

  public ClassLitExpr {
    Objects.requireNonNull(type, "type");
  }
}
