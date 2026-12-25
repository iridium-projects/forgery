package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;

/**
 * A wildcard type reference with optional upper and lower bounds.
 *
 * @param extendsBounds the upper bounds
 * @param superBounds the lower bounds
 */
public record WildcardRef(List<TypeRef> extendsBounds, List<TypeRef> superBounds) implements TypeRef {

  /**
   * Creates a wildcard reference, copying both bound lists.
   */
  public WildcardRef {
    extendsBounds = List.copyOf(Objects.requireNonNull(extendsBounds, "extendsBounds"));
    superBounds = List.copyOf(Objects.requireNonNull(superBounds, "superBounds"));
  }

  /**
   * Creates an unbounded wildcard reference.
   *
   * @return an unbounded wildcard
   */
  public static WildcardRef unbounded() {
    return new WildcardRef(List.of(), List.of());
  }

  /**
   * Creates a wildcard with an upper bound.
   *
   * @param bound the upper bound
   * @return a bounded wildcard
   */
  public static WildcardRef extends_(final TypeRef bound) {
    return new WildcardRef(List.of(bound), List.of());
  }

  /**
   * Creates a wildcard with a lower bound.
   *
   * @param bound the lower bound
   * @return a bounded wildcard
   */
  public static WildcardRef super_(final TypeRef bound) {
    return new WildcardRef(List.of(), List.of(bound));
  }
}
