package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record NewExpr(TypeRef type, List<Expr> arguments) implements Expr {

  public NewExpr {
    Objects.requireNonNull(type, "type");
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
