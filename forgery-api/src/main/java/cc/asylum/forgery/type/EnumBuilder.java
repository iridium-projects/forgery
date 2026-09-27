package cc.asylum.forgery.type;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.member.EnumConstantBuilder;
import cc.asylum.forgery.member.MethodBuilder;
import cc.asylum.forgery.model.EnumConstantSpec;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class EnumBuilder extends TypeBuilder<EnumBuilder> {

  private final List<EnumConstantSpec> constants = new ArrayList<>();

  public EnumBuilder(final String name) {
    super(TypeKind.ENUM, name);
  }

  public EnumBuilder constant(final String name) {
    this.constants.add(new EnumConstantBuilder(name).build());
    return this;
  }

  public EnumBuilder constant(final String name, final Expr... args) {
    this.constants.add(new EnumConstantBuilder(name).args(args).build());
    return this;
  }

  public EnumBuilder constant(final String name, final Consumer<EnumConstantBuilder> configure) {
    final EnumConstantBuilder builder = new EnumConstantBuilder(name);
    configure.accept(builder);
    this.constants.add(builder.build());
    return this;
  }

  public EnumBuilder constructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this;
  }

  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), this.constants, List.of());
  }
}
