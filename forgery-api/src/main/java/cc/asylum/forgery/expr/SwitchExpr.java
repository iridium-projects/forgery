package cc.asylum.forgery.expr;

import cc.asylum.forgery.stmt.SwitchCase;
import java.util.List;
import java.util.Objects;

public record SwitchExpr(Expr selector, List<SwitchCase> cases) implements Expr {

  public SwitchExpr {
    Objects.requireNonNull(selector, "selector");
    cases = List.copyOf(Objects.requireNonNull(cases, "cases"));
  }
}
