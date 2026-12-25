package io.iridium4j.forgery.member;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.EnumConstantSpec;
import io.iridium4j.forgery.model.Javadoc;
import io.iridium4j.forgery.model.TypeDecl;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Builder for a single enum constant.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link EnumConstantSpec}.
 */
public final class EnumConstantBuilder {

  private final String name;
  private final List<Expr> arguments = new ArrayList<>();
  private TypeDecl anonymousBody;
  private Javadoc javadoc;

  /**
   * Creates a builder for an enum constant with the given name.
   *
   * @param name the constant name
   */
  public EnumConstantBuilder(final String name) {
    this.name = name;
  }

  /**
   * Adds constructor arguments for the constant.
   *
   * @param args the constructor arguments
   * @return this builder for chaining
   */
  public EnumConstantBuilder args(final Expr... args) {
    this.arguments.addAll(List.of(args));
    return this;
  }

  /**
   * Sets an anonymous class body for the constant.
   *
   * @param anonymousBody the anonymous body declaration
   * @return this builder for chaining
   */
  public EnumConstantBuilder anonymousBody(final TypeDecl anonymousBody) {
    this.anonymousBody = anonymousBody;
    return this;
  }

  /**
   * Sets the Javadoc text for the constant.
   *
   * @param text the Javadoc body
   * @return this builder for chaining
   */
  public EnumConstantBuilder javadoc(final String text) {
    this.javadoc = new Javadoc(text);
    return this;
  }

  /**
   * Builds the enum constant from the current state.
   *
   * @return an immutable enum constant
   */
  public EnumConstantSpec build() {
    return new EnumConstantSpec(
        this.name,
        this.arguments,
        Optional.ofNullable(this.anonymousBody),
        Optional.ofNullable(this.javadoc)
    );
  }
}
