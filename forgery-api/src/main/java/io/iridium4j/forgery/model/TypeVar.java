package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable model of a type variable declaration and its bounds.
 *
 * @param name the type variable name
 * @param bounds the upper bounds of the type variable
 */
public record TypeVar(String name, List<TypeRef> bounds) {

  /**
   * Creates a type variable, validating the name and copying the bounds.
   */
  public TypeVar {
    name = Names.requireTypeIdentifier(name);
    bounds = List.copyOf(Objects.requireNonNull(bounds, "bounds"));
  }

  /**
   * Creates an unbounded type variable.
   *
   * @param name the type variable name
   * @return a new unbounded type variable
   */
  public static TypeVar of(final String name) {
    return new TypeVar(name, List.of());
  }
}
