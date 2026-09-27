package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record ForEachStmt(TypeRef type, String name, Expr iterable, List<Stmt> body) implements Stmt {

  public ForEachStmt {
    Objects.requireNonNull(type, "type");
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(iterable, "iterable");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
