package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.Objects;

public record ThrowStmt(Expr value) implements Stmt {

  public ThrowStmt {
    Objects.requireNonNull(value, "value");
  }
}
