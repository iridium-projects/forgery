package io.iridium4j.forgery.member;

import io.iridium4j.forgery.model.RecordComponentSpec;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.type.ElementSupport;

/**
 * Builder for a single record component.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link RecordComponentSpec}.
 */
public final class RecordComponentBuilder extends ElementSupport<RecordComponentBuilder> {

  private final String name;
  private final TypeRef type;

  /**
   * Creates a builder for a record component.
   *
   * @param name the component name
   * @param type the component type
   */
  public RecordComponentBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  /**
   * Builds the record component from the current state.
   *
   * @return an immutable record component
   */
  public RecordComponentSpec build() {
    return new RecordComponentSpec(this.name, this.type, this.annotations, this.javadocOpt());
  }
}
