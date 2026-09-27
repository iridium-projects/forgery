package cc.asylum.forgery.type;

import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Optional;

public final class InterfaceBuilder extends TypeBuilder<InterfaceBuilder> {

  public InterfaceBuilder(final String name) {
    super(TypeKind.INTERFACE, name);
  }

  public InterfaceBuilder extends_(final TypeRef type) {
    return this.implements_(type);
  }

  public InterfaceBuilder extends_(final Class<?> type) {
    return this.implements_(type);
  }

  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), List.of(), List.of());
  }
}
