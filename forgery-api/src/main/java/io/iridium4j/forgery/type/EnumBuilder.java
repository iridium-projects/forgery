package io.iridium4j.forgery.type;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.member.EnumConstantBuilder;
import io.iridium4j.forgery.member.MethodBuilder;
import io.iridium4j.forgery.model.EnumConstantSpec;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for enum type declarations.
 *
 * <p>Instances are mutable and not thread-safe; each {@link #build()} call
 * snapshots the current state into an immutable {@link TypeDecl}.
 */
public final class EnumBuilder extends TypeBuilder<EnumBuilder> {

  private final List<EnumConstantSpec> constants = new ArrayList<>();

  /**
   * Creates a builder for an enum with the given simple name.
   *
   * @param name the enum name
   */
  public EnumBuilder(final String name) {
    super(TypeKind.ENUM, name);
  }

  /**
   * Adds an enum constant with no arguments.
   *
   * @param name the constant name
   * @return this builder for chaining
   */
  public EnumBuilder constant(final String name) {
    this.constants.add(new EnumConstantBuilder(name).build());
    return this;
  }

  /**
   * Adds an enum constant with constructor arguments.
   *
   * @param name the constant name
   * @param args the constructor arguments
   * @return this builder for chaining
   */
  public EnumBuilder constant(final String name, final Expr... args) {
    this.constants.add(new EnumConstantBuilder(name).args(args).build());
    return this;
  }

  /**
   * Adds an enum constant configured through a builder callback.
   *
   * @param name the constant name
   * @param configure callback receiving the constant builder
   * @return this builder for chaining
   */
  public EnumBuilder constant(final String name, final Consumer<EnumConstantBuilder> configure) {
    final EnumConstantBuilder builder = new EnumConstantBuilder(name);
    configure.accept(builder);
    this.constants.add(builder.build());
    return this;
  }

  /**
   * Adds a constructor configured through a builder callback.
   *
   * @param configure callback receiving the constructor builder
   * @return this builder for chaining
   */
  public EnumBuilder constructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this;
  }

  /**
   * Builds the enum declaration from the current state.
   *
   * @return an immutable enum declaration
   */
  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), this.constants, List.of());
  }
}
