package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record SuperCallStmt(List<Expr> arguments) implements Stmt {

  public SuperCallStmt {
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
