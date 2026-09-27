package cc.asylum.forgery.member;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.AnnotationMemberSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.ElementSupport;
import java.util.Optional;

public final class AnnotationMemberBuilder extends ElementSupport<AnnotationMemberBuilder> {

  private final String name;
  private final TypeRef type;
  private Expr defaultValue;

  public AnnotationMemberBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  public AnnotationMemberBuilder defaultValue(final Expr value) {
    this.defaultValue = value;
    return this;
  }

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
