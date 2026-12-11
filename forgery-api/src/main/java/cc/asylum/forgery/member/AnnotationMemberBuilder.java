package cc.asylum.forgery.member;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.AnnotationMemberSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.ElementSupport;
import java.util.Optional;

/**
 * Builder for a single annotation type member.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link AnnotationMemberSpec}.
 */
public final class AnnotationMemberBuilder extends ElementSupport<AnnotationMemberBuilder> {

  private final String name;
  private final TypeRef type;
  private Expr defaultValue;

  /**
   * Creates a builder for an annotation member.
   *
   * @param name the member name
   * @param type the member type
   */
  public AnnotationMemberBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  /**
   * Sets the member's default value expression.
   *
   * @param value the default value expression
   * @return this builder for chaining
   */
  public AnnotationMemberBuilder defaultValue(final Expr value) {
    this.defaultValue = value;
    return this;
  }

  /**
   * Builds the annotation member from the current state.
   *
   * @return an immutable annotation member
   */
  public AnnotationMemberSpec build() {
    return new AnnotationMemberSpec(
        this.name,
        this.type,
        this.modifiers(),
        this.annotations,
        this.javadocOpt(),
        Optional.ofNullable(this.defaultValue)
    );
  }
}
