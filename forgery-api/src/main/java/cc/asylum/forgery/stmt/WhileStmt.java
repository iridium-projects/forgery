package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record WhileStmt(Expr condition, List<Stmt> body) implements Stmt {

  public WhileStmt {
    Objects.requireNonNull(condition, "condition");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
