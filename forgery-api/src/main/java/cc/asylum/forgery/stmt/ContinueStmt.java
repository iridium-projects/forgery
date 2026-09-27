package cc.asylum.forgery.stmt;

import cc.asylum.forgery.model.Names;

public record ContinueStmt(String label) implements Stmt {

  public ContinueStmt {
    label = Names.requireIdentifierOrNull(label);
  }
}
