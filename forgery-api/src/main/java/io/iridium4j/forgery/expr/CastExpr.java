package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A cast expression, {@code (type) value}.
 *
 * @param type the target type
 * @param value the expression being cast
 */
public record CastExpr(TypeRef type, Expr value) implements Expr {

  /** Canonical constructor; validates that no component is {@code null}. */
  public CastExpr {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(value, "value");
  }
}
