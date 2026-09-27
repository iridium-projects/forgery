package cc.asylum.forgery.member;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.FieldSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.ElementSupport;
import java.util.Optional;

public final class FieldBuilder extends ElementSupport<FieldBuilder> {

  private final String name;
  private final TypeRef type;
  private Expr initializer;

  public FieldBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  public FieldBuilder init(final Expr initializer) {
    this.initializer = initializer;
    return this;
  }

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
