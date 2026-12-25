package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * A single case within a switch statement or expression.
 *
 * <p>A case may carry constant labels, a type pattern with an optional guard,
 * a statement body, or a yield value for switch expressions. The
 * {@code defaultCase} flag marks the default arm.
 *
 * @param labels the immutable case labels
 * @param patternType the pattern type, or {@code null}
 * @param patternName the pattern binding name, or {@code null}
 * @param guard the optional pattern guard, or {@code null}
 * @param body the immutable statement body
 * @param yieldValue the yielded value, or {@code null}
 * @param defaultCase whether this is the default case
 */
public record SwitchCase(
    List<Expr> labels,
    TypeRef patternType,
    String patternName,
    Expr guard,
    List<Stmt> body,
    Expr yieldValue,
    boolean defaultCase
) {

  /** Canonical constructor; copies lists and validates the pattern name. */
  public SwitchCase {
    labels = List.copyOf(Objects.requireNonNull(labels, "labels"));
    patternName = Names.requireIdentifierOrNull(patternName);
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
