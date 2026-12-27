package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;

/**
 * A reference to a type variable, optionally carrying bounds.
 *
 * @param name the type variable name
 * @param bounds the bounds applied at the reference site
 */
public record TypeVarRef(String name, List<TypeRef> bounds) implements TypeRef {

  /**
   * Creates a type variable reference, validating the name and copying the
   * bounds.
   */
  public TypeVarRef {
    name = Names.requireTypeIdentifier(name);
    bounds = List.copyOf(Objects.requireNonNull(bounds, "bounds"));
  }

  /**
   * Returns a new reference with an additional bound.
   *
   * @param bound the bound to add
   * @return a new type variable reference
   */
  public TypeVarRef bound(final TypeRef bound) {
    final List<TypeRef> next = new java.util.ArrayList<>(this.bounds);
    next.add(bound);
    return new TypeVarRef(this.name, next);
  }
}
