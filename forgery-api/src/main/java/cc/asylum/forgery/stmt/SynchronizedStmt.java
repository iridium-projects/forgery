package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record SynchronizedStmt(Expr monitor, List<Stmt> body) implements Stmt {

  public SynchronizedStmt {
    Objects.requireNonNull(monitor, "monitor");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
