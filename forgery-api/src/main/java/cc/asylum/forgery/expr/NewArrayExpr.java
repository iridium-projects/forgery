package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record NewArrayExpr(TypeRef component, Expr size, List<Expr> values) implements Expr {

  public NewArrayExpr {
    Objects.requireNonNull(component, "component");
    values = List.copyOf(Objects.requireNonNull(values, "values"));
  }
}
