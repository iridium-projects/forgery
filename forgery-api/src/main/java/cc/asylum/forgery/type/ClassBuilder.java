package cc.asylum.forgery.type;

import cc.asylum.forgery.member.MethodBuilder;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class ClassBuilder extends TypeBuilder<ClassBuilder> {

  private TypeRef superclass;

  public ClassBuilder(final String name) {
    super(TypeKind.CLASS, name);
  }

  public ClassBuilder extends_(final TypeRef type) {
    this.superclass = type;
    return this;
  }

  public ClassBuilder extends_(final Class<?> type) {
    return this.extends_(TypeRef.of(type));
  }

  public ClassBuilder constructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this;
  }

  @Override
  public TypeDecl build() {
    return this.build(Optional.ofNullable(this.superclass), List.of(), List.of(), List.of());
  }
}
