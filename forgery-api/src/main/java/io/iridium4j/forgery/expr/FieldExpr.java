package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import java.util.Objects;

/**
 * An instance field access expression, {@code receiver.name}.
 *
 * @param receiver the expression whose field is read
 * @param name the field name
 */
public record FieldExpr(Expr receiver, String name) implements Expr {

  /** Canonical constructor; validates the receiver and field name. */
  public FieldExpr {
    Objects.requireNonNull(receiver, "receiver");
    name = Names.requireIdentifier(name);
  }
}
