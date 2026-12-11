package cc.asylum.forgery.type;

import cc.asylum.forgery.member.MethodBuilder;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for class type declarations.
 *
 * <p>Instances are mutable and not thread-safe; each {@link #build()} call
 * snapshots the current state into an immutable {@link TypeDecl}.
 */
public final class ClassBuilder extends TypeBuilder<ClassBuilder> {

  private TypeRef superclass;

  /**
   * Creates a builder for a class with the given simple name.
   *
   * @param name the class name
   */
  public ClassBuilder(final String name) {
    super(TypeKind.CLASS, name);
  }

  /**
   * Sets the superclass of this class.
   *
   * @param type the superclass type
   * @return this builder for chaining
   */
  public ClassBuilder extends_(final TypeRef type) {
    this.superclass = type;
    return this;
  }

  /**
   * Sets the superclass of this class.
   *
   * @param type the superclass type
   * @return this builder for chaining
   */
  public ClassBuilder extends_(final Class<?> type) {
    return this.extends_(TypeRef.of(type));
  }

  /**
   * Adds a constructor configured through a builder callback.
   *
   * @param configure callback receiving the constructor builder
   * @return this builder for chaining
   */
  public ClassBuilder constructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this;
  }

  /**
   * Builds the class declaration from the current state.
   *
   * @return an immutable class declaration
   */
  @Override
  public TypeDecl build() {
    return this.build(Optional.ofNullable(this.superclass), List.of(), List.of(), List.of());
  }
}
