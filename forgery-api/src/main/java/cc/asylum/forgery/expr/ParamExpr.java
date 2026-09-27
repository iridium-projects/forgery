package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record ParamExpr(String name, TypeRef type) implements Expr {

  public ParamExpr {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
  }
}
