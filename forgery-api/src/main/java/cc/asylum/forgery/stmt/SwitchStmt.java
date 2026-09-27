package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record SwitchStmt(Expr selector, List<SwitchCase> cases) implements Stmt {

  public SwitchStmt {
    Objects.requireNonNull(selector, "selector");
    cases = List.copyOf(Objects.requireNonNull(cases, "cases"));
  }
}
