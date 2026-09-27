package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record StaticFieldExpr(TypeRef owner, String name) implements Expr {

  public StaticFieldExpr {
    Objects.requireNonNull(owner, "owner");
    name = Names.requireIdentifier(name);
  }
}
