package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * A {@code switch} statement.
 *
 * @param selector the switch selector expression
 * @param cases the immutable list of cases
 */
public record SwitchStmt(Expr selector, List<SwitchCase> cases) implements Stmt {

  /** Canonical constructor; validates the selector and copies the cases. */
  public SwitchStmt {
    Objects.requireNonNull(selector, "selector");
    cases = List.copyOf(Objects.requireNonNull(cases, "cases"));
  }
}
