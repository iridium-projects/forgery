package io.iridium4j.forgery.type;

import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Optional;

/**
 * Builder for interface type declarations.
 *
 * <p>Instances are mutable and not thread-safe; each {@link #build()} call
 * snapshots the current state into an immutable {@link TypeDecl}.
 */
public final class InterfaceBuilder extends TypeBuilder<InterfaceBuilder> {

  /**
   * Creates a builder for an interface with the given simple name.
   *
   * @param name the interface name
   */
  public InterfaceBuilder(final String name) {
    super(TypeKind.INTERFACE, name);
  }

  /**
   * Adds a superinterface, expressed with {@code extends} syntax.
   *
   * @param type the superinterface type
   * @return this builder for chaining
   */
  public InterfaceBuilder extends_(final TypeRef type) {
    return this.implements_(type);
  }

  /**
   * Adds a superinterface, expressed with {@code extends} syntax.
   *
   * @param type the superinterface type
   * @return this builder for chaining
   */
  public InterfaceBuilder extends_(final Class<?> type) {
    return this.implements_(type);
  }

  /**
   * Builds the interface declaration from the current state.
   *
   * @return an immutable interface declaration
   */
  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), List.of(), List.of());
  }
}
