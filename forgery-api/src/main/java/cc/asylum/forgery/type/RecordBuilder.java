package cc.asylum.forgery.type;

import cc.asylum.forgery.member.MethodBuilder;
import cc.asylum.forgery.member.RecordComponentBuilder;
import cc.asylum.forgery.model.RecordComponentSpec;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class RecordBuilder extends TypeBuilder<RecordBuilder> {

  private final List<RecordComponentSpec> components = new ArrayList<>();

  public RecordBuilder(final String name) {
    super(TypeKind.RECORD, name);
  }

  public RecordBuilder component(final TypeRef type, final String name) {
    this.components.add(new RecordComponentBuilder(name, type).build());
    return this;
  }

  public RecordBuilder component(final Class<?> type, final String name) {
    return this.component(TypeRef.of(type), name);
  }

  public RecordBuilder component(
    final TypeRef type,
    final String name,
    final Consumer<RecordComponentBuilder> configure) {
    final RecordComponentBuilder builder = new RecordComponentBuilder(name, type);
    configure.accept(builder);

    this.components.add(builder.build());
    return this;
  }

  public RecordBuilder component(
    final Class<?> type,
    final String name,
    final Consumer<RecordComponentBuilder> configure) {
    return this.component(TypeRef.of(type), name, configure);
  }

  public RecordBuilder compactConstructor(final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder("<init>", true);
    builder.compact();
    configure.accept(builder);

    this.methods.add(builder.build());
    return this;
  }

  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), this.components, List.of(), List.of());
  }
}
