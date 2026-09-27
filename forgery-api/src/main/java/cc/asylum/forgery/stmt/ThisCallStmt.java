package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record ThisCallStmt(List<Expr> arguments) implements Stmt {

  public ThisCallStmt {
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
