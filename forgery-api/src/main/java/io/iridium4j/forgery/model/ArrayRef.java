package io.iridium4j.forgery.model;

import java.util.Objects;

/**
 * An array type reference with one or more dimensions.
 *
 * @param component the component type
 * @param dimensions the number of array dimensions, at least one
 */
public record ArrayRef(TypeRef component, int dimensions) implements TypeRef {

  /**
   * Creates an array reference.
   *
   * @throws IllegalArgumentException if {@code dimensions} is less than one
   */
  public ArrayRef {
    Objects.requireNonNull(component, "component");
    if (dimensions < 1) {
      throw new IllegalArgumentException("dimensions must be >= 1");
    }
  }
}
