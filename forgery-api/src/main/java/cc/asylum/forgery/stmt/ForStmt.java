package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record ForStmt(List<Stmt> init, Expr condition, List<Stmt> update, List<Stmt> body) implements Stmt {

  public ForStmt {
    init = List.copyOf(Objects.requireNonNull(init, "init"));
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    update = List.copyOf(Objects.requireNonNull(update, "update"));
  }
}
