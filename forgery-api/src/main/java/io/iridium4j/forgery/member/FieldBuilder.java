package io.iridium4j.forgery.member;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.FieldSpec;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.type.ElementSupport;
import java.util.Optional;

/**
 * Builder for a field declaration.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link FieldSpec}.
 */
public final class FieldBuilder extends ElementSupport<FieldBuilder> {

  private final String name;
  private final TypeRef type;
  private Expr initializer;

  /**
   * Creates a builder for a field.
   *
   * @param name the field name
   * @param type the field type
   */
  public FieldBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  /**
   * Sets the field initializer expression.
   *
   * @param initializer the initializer expression
   * @return this builder for chaining
   */
  public FieldBuilder init(final Expr initializer) {
    this.initializer = initializer;
    return this;
  }

  /**
   * Builds the field from the current state.
   *
   * @return an immutable field declaration
   */
  public FieldSpec build() {
    return new FieldSpec(
        this.name,
        this.type,
        this.modifiers(),
        this.annotations,
        this.javadocOpt(),
        Optional.ofNullable(this.initializer)
    );
  }
}
