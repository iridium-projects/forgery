package io.iridium4j.forgery.member;

import io.iridium4j.forgery.model.ParameterSpec;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.type.ElementSupport;
import javax.lang.model.element.Modifier;

/**
 * Builder for a method, constructor or record-component parameter.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link ParameterSpec}.
 */
public final class ParameterBuilder extends ElementSupport<ParameterBuilder> {

  private final String name;
  private final TypeRef type;
  private boolean varargs;

  /**
   * Creates a builder for a parameter.
   *
   * @param name the parameter name
   * @param type the parameter type
   */
  public ParameterBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  /**
   * Marks this parameter as variadic.
   *
   * @return this builder for chaining
   */
  public ParameterBuilder varargs() {
    this.varargs = true;
    return this;
  }

  /**
   * Adds the {@code final} modifier.
   *
   * @return this builder for chaining
   */
  public ParameterBuilder final_() {
    return this.addModifier(Modifier.FINAL);
  }

  /**
   * Builds the parameter from the current state.
   *
   * @return an immutable parameter declaration
   */
  public ParameterSpec build() {
    return new ParameterSpec(
      this.name,
      this.type,
      this.modifiers(),
      this.annotations,
      this.varargs);
  }
}
