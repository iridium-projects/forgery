package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * An array creation expression, either sized or initialized.
 *
 * <p>When {@code size} is non-{@code null} the array is created with that size;
 * otherwise the array is initialized from {@code values}.
 *
 * @param component the component type
 * @param size the size expression, or {@code null} for an initializer
 * @param values the immutable initializer values
 */
public record NewArrayExpr(TypeRef component, Expr size, List<Expr> values) implements Expr {

  /** Canonical constructor; validates the component and copies the values. */
  public NewArrayExpr {
    Objects.requireNonNull(component, "component");
    values = List.copyOf(Objects.requireNonNull(values, "values"));
  }
}
