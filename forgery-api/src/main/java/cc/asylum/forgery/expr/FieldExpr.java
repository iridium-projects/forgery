package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import java.util.Objects;

public record FieldExpr(Expr receiver, String name) implements Expr {

  public FieldExpr {
    Objects.requireNonNull(receiver, "receiver");
    name = Names.requireIdentifier(name);
  }
}
