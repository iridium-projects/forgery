package io.iridium4j.forgery.type;

import io.iridium4j.forgery.member.MethodBuilder;
import io.iridium4j.forgery.member.RecordComponentBuilder;
import io.iridium4j.forgery.model.RecordComponentSpec;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for record type declarations.
 *
 * <p>Instances are mutable and not thread-safe; each {@link #build()} call
 * snapshots the current state into an immutable {@link TypeDecl}.
 */
public final class RecordBuilder extends TypeBuilder<RecordBuilder> {

  private final List<RecordComponentSpec> components = new ArrayList<>();

  /**
   * Creates a builder for a record with the given simple name.
   *
   * @param name the record name
   */
  public RecordBuilder(final String name) {
    super(TypeKind.RECORD, name);
  }

  /**
   * Adds a record component.
   *
   * @param type the component type
   * @param name the component name
   * @return this builder for chaining
   */
  public RecordBuilder component(final TypeRef type, final String name) {
    this.components.add(new RecordComponentBuilder(name, type).build());
    return this;
  }

  /**
   * Adds a record component.
   *
   * @param type the component type
   * @param name the component name
   * @return this builder for chaining
   */
  public RecordBuilder component(final Class<?> type, final String name) {
    return this.component(TypeRef.of(type), name);
  }

  /**
   * Adds a record component configured through a builder callback.
   *
   * @param type the component type
   * @param name the component name
   * @param configure callback receiving the component builder
   * @return this builder for chaining
   */
  public RecordBuilder component(
    final TypeRef type,
    final String name,
    final Consumer<RecordComponentBuilder> configure) {
    final RecordComponentBuilder builder = new RecordComponentBuilder(name, type);
    configure.accept(builder);

    this.components.add(builder.build());
    return this;
  }

  /**
   * Adds a record component configured through a builder callback.
   *
   * @param type the component type
   * @param name the component name
   * @param configure callback receiving the component builder
   * @return this builder for chaining
   */
  public RecordBuilder component(
    final Class<?> type,
    final String name,
    final Consumer<RecordComponentBuilder> configure) {
    return this.component(TypeRef.of(type), name, configure);
  }

  /**
   * Adds a compact canonical constructor configured through a callback.
   *
   * @param configure callback receiving the constructor builder
   * @return this builder for chaining
   */
  public RecordBuilder compactConstructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    builder.compact();
    configure.accept(builder);

    this.methods.add(builder.build());
    return this;
  }

  /**
   * Builds the record declaration from the current state.
   *
   * @return an immutable record declaration
   */
  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), this.components, List.of(), List.of());
  }
}
