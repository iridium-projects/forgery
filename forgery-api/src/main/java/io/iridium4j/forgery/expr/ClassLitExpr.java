package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A class literal expression, {@code Type.class}.
 *
 * @param type the referenced type
 */
public record ClassLitExpr(TypeRef type) implements Expr {

  /** Canonical constructor; validates that the type is non-{@code null}. */
  public ClassLitExpr {
    Objects.requireNonNull(type, "type");
  }
}
