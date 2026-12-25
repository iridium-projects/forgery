package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A reference to a method parameter, carrying its declared type.
 *
 * @param name the parameter name
 * @param type the parameter's type
 */
public record ParamExpr(String name, TypeRef type) implements Expr {

  /** Canonical constructor; validates the name and type. */
  public ParamExpr {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
  }
}
