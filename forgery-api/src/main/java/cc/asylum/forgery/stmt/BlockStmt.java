package cc.asylum.forgery.stmt;

import java.util.List;
import java.util.Objects;

public record BlockStmt(List<Stmt> statements) implements Stmt {

  public BlockStmt {
    statements = List.copyOf(Objects.requireNonNull(statements, "statements"));
  }
}
