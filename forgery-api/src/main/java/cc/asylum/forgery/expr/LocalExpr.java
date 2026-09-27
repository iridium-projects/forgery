package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record LocalExpr(String name, TypeRef type) implements Expr {

  public LocalExpr {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
  }
}
