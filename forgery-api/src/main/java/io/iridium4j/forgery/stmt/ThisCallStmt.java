package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * An explicit same-class constructor invocation, {@code this(args...)}.
 *
 * @param arguments the immutable argument list
 */
public record ThisCallStmt(List<Expr> arguments) implements Stmt {

  /** Canonical constructor; copies the arguments into an immutable list. */
  public ThisCallStmt {
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
