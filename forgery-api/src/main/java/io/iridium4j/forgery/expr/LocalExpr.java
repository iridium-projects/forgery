package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A reference to a local variable, carrying its declared type.
 *
 * @param name the variable name
 * @param type the variable's type
 */
public record LocalExpr(String name, TypeRef type) implements Expr {

  /** Canonical constructor; validates the name and type. */
  public LocalExpr {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
  }
}
