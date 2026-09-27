package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record InstanceOfExpr(Expr value, TypeRef type, String binding) implements Expr {

  public InstanceOfExpr {
    Objects.requireNonNull(value, "value");
    Objects.requireNonNull(type, "type");
    binding = Names.requireIdentifierOrNull(binding);
  }
}
