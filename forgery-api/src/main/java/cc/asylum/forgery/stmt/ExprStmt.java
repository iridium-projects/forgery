package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.Objects;

public record ExprStmt(Expr expression) implements Stmt {

  public ExprStmt {
    Objects.requireNonNull(expression, "expression");
  }
}
