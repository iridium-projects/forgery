package io.iridium4j.forgery.stmt;

import java.util.List;
import java.util.Objects;

/**
 * A braced block statement containing a sequence of statements.
 *
 * @param statements the immutable block contents
 */
public record BlockStmt(List<Stmt> statements) implements Stmt {

  /** Canonical constructor; copies the statements into an immutable list. */
  public BlockStmt {
    statements = List.copyOf(Objects.requireNonNull(statements, "statements"));
  }
}
