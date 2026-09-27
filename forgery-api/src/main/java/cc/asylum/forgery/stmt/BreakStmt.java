package cc.asylum.forgery.stmt;

import cc.asylum.forgery.model.Names;

public record BreakStmt(String label) implements Stmt {

  public BreakStmt {
    label = Names.requireIdentifierOrNull(label);
  }
}
