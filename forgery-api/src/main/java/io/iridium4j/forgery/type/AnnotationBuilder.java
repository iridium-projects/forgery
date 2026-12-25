package io.iridium4j.forgery.type;

import io.iridium4j.forgery.member.AnnotationMemberBuilder;
import io.iridium4j.forgery.model.AnnotationMemberSpec;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for annotation type declarations.
 *
 * <p>Instances are mutable and not thread-safe; each {@link #build()} call
 * snapshots the current state into an immutable {@link TypeDecl}.
 */
public final class AnnotationBuilder extends TypeBuilder<AnnotationBuilder> {

  private final List<AnnotationMemberSpec> members = new ArrayList<>();

  /**
   * Creates a builder for an annotation type with the given simple name.
   *
   * @param name the annotation type name
   */
  public AnnotationBuilder(final String name) {
    super(TypeKind.ANNOTATION, name);
  }

  /**
   * Adds an annotation member with no default value.
   *
   * @param name the member name
   * @param type the member type
   * @return this builder for chaining
   */
  public AnnotationBuilder member(final String name, final TypeRef type) {
    this.members.add(new AnnotationMemberBuilder(name, type).build());
    return this;
  }

  /**
   * Adds an annotation member with no default value.
   *
   * @param name the member name
   * @param type the member type
   * @return this builder for chaining
   */
  public AnnotationBuilder member(final String name, final Class<?> type) {
    return this.member(name, TypeRef.of(type));
  }

  /**
   * Adds an annotation member configured through a builder callback.
   *
   * @param name the member name
   * @param type the member type
   * @param configure callback receiving the member builder
   * @return this builder for chaining
   */
  public AnnotationBuilder member(final String name, final TypeRef type, final Consumer<AnnotationMemberBuilder> configure) {
    final AnnotationMemberBuilder builder = new AnnotationMemberBuilder(name, type);
    configure.accept(builder);
    this.members.add(builder.build());
    return this;
  }

  /**
   * Adds an annotation member configured through a builder callback.
   *
   * @param name the member name
   * @param type the member type
   * @param configure callback receiving the member builder
   * @return this builder for chaining
   */
  public AnnotationBuilder member(final String name, final Class<?> type, final Consumer<AnnotationMemberBuilder> configure) {
    return this.member(name, TypeRef.of(type), configure);
  }

  /**
   * Builds the annotation declaration from the current state.
   *
   * @return an immutable annotation declaration
   */
  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), List.of(), this.members);
  }
}
