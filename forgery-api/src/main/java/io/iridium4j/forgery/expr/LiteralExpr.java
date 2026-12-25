package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A literal expression such as a number, character, boolean or string.
 *
 * @param type the static type of the literal
 * @param value the literal value
 * @param textBlock whether a string literal is rendered as a text block
 */
public record LiteralExpr(TypeRef type, Object value, boolean textBlock) implements Expr {

  /** Creates a non-text-block literal. */
  public LiteralExpr(final TypeRef type, final Object value) {
    this(type, value, false);
  }

  /** Canonical constructor; validates the type and value. */
  public LiteralExpr {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(value, "value");
  }
}
