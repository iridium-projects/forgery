package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * A {@code synchronized} block over a monitor expression.
 *
 * @param monitor the monitor expression
 * @param body the immutable block body
 */
public record SynchronizedStmt(Expr monitor, List<Stmt> body) implements Stmt {

  /** Canonical constructor; validates the monitor and copies the body. */
  public SynchronizedStmt {
    Objects.requireNonNull(monitor, "monitor");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
