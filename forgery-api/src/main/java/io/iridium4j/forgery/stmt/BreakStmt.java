package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.model.Names;

/**
 * A {@code break} statement, optionally labeled.
 *
 * @param label the target label, or {@code null} for an unlabeled break
 */
public record BreakStmt(String label) implements Stmt {

  /** Canonical constructor; validates the optional label. */
  public BreakStmt {
    label = Names.requireIdentifierOrNull(label);
  }
}
