package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.model.Names;

/**
 * A {@code continue} statement, optionally labeled.
 *
 * @param label the target label, or {@code null} for an unlabeled continue
 */
public record ContinueStmt(String label) implements Stmt {

  /** Canonical constructor; validates the optional label. */
  public ContinueStmt {
    label = Names.requireIdentifierOrNull(label);
  }
}
