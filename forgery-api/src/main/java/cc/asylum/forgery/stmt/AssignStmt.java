package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.Objects;

public record AssignStmt(Expr target, Expr value) implements Stmt {

  public AssignStmt {
    Objects.requireNonNull(target, "target");
    Objects.requireNonNull(value, "value");
  }
}
