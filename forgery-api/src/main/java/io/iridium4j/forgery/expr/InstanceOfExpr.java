package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.Objects;

/**
 * An {@code instanceof} expression, optionally with a pattern binding.
 *
 * @param value the expression being tested
 * @param type the tested type
 * @param binding the binding variable name, or {@code null} for a plain test
 */
public record InstanceOfExpr(Expr value, TypeRef type, String binding) implements Expr {

  /** Canonical constructor; validates components and the optional binding. */
  public InstanceOfExpr {
    Objects.requireNonNull(value, "value");
    Objects.requireNonNull(type, "type");
    binding = Names.requireIdentifierOrNull(binding);
  }
}
