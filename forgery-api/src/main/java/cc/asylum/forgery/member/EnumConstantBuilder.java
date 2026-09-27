package cc.asylum.forgery.member;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.EnumConstantSpec;
import cc.asylum.forgery.model.Javadoc;
import cc.asylum.forgery.model.TypeDecl;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class EnumConstantBuilder {

  private final String name;
  private final List<Expr> arguments = new ArrayList<>();
  private TypeDecl anonymousBody;
  private Javadoc javadoc;

  public EnumConstantBuilder(final String name) {
    this.name = name;
  }

  public EnumConstantBuilder args(final Expr... args) {
    this.arguments.addAll(List.of(args));
    return this;
  }

  public EnumConstantBuilder anonymousBody(final TypeDecl anonymousBody) {
    this.anonymousBody = anonymousBody;
    return this;
  }

  public EnumConstantBuilder javadoc(final String text) {
    this.javadoc = new Javadoc(text);
    return this;
  }

  public EnumConstantSpec build() {
    return new EnumConstantSpec(
        this.name,
        this.arguments,
        Optional.ofNullable(this.anonymousBody),
        Optional.ofNullable(this.javadoc)
    );
  }
}
