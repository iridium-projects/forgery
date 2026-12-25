package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;

/**
 * A parameterized (generic) type reference.
 *
 * @param raw the raw type
 * @param arguments the type arguments
 */
public record ParameterizedRef(TypeRef raw, List<TypeRef> arguments) implements TypeRef {

  /**
   * Creates a parameterized reference, validating the raw type and copying the
   * arguments.
   */
  public ParameterizedRef {
    Objects.requireNonNull(raw, "raw");
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
