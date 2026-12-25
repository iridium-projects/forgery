package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A static field access expression, {@code Owner.name}.
 *
 * @param owner the declaring type
 * @param name the field name
 */
public record StaticFieldExpr(TypeRef owner, String name) implements Expr {

  /** Canonical constructor; validates the owner and field name. */
  public StaticFieldExpr {
    Objects.requireNonNull(owner, "owner");
    name = Names.requireIdentifier(name);
  }
}
