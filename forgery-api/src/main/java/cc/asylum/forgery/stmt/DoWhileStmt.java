package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record DoWhileStmt(List<Stmt> body, Expr condition) implements Stmt {

  public DoWhileStmt {
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    Objects.requireNonNull(condition, "condition");
  }
}
