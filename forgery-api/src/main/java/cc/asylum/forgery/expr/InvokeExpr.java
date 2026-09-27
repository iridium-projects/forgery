package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import java.util.List;
import java.util.Objects;

public record InvokeExpr(Expr receiver, String name, List<Expr> arguments) implements Expr {

  public InvokeExpr {
    Objects.requireNonNull(receiver, "receiver");
    name = Names.requireIdentifier(name);

    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
