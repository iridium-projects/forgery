package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record InvokeStaticExpr(TypeRef owner, String name, List<Expr> arguments) implements Expr {

  public InvokeStaticExpr {
    Objects.requireNonNull(owner, "owner");
    name = Names.requireIdentifier(name);
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
