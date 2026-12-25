package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.stmt.SwitchCase;
import java.util.List;
import java.util.Objects;

/**
 * A switch expression, {@code switch (selector) { cases }}.
 *
 * @param selector the switch selector expression
 * @param cases the immutable list of cases
 */
public record SwitchExpr(Expr selector, List<SwitchCase> cases) implements Expr {

  /** Canonical constructor; validates the selector and copies the cases. */
  public SwitchExpr {
    Objects.requireNonNull(selector, "selector");
    cases = List.copyOf(Objects.requireNonNull(cases, "cases"));
  }
}
