package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * An explicit superclass constructor invocation, {@code super(args...)}.
 *
 * @param arguments the immutable argument list
 */
public record SuperCallStmt(List<Expr> arguments) implements Stmt {

  /** Canonical constructor; copies the arguments into an immutable list. */
  public SuperCallStmt {
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
