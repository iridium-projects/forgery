package cc.asylum.forgery.type;

import cc.asylum.forgery.member.AnnotationMemberBuilder;
import cc.asylum.forgery.model.AnnotationMemberSpec;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public final class AnnotationBuilder extends TypeBuilder<AnnotationBuilder> {

  private final List<AnnotationMemberSpec> members = new ArrayList<>();

  public AnnotationBuilder(final String name) {
    super(TypeKind.ANNOTATION, name);
  }

  public AnnotationBuilder member(final String name, final TypeRef type) {
    this.members.add(new AnnotationMemberBuilder(name, type).build());
    return this;
  }

  public AnnotationBuilder member(final String name, final Class<?> type) {
    return this.member(name, TypeRef.of(type));
  }

  public AnnotationBuilder member(final String name, final TypeRef type, final Consumer<AnnotationMemberBuilder> configure) {
    final AnnotationMemberBuilder builder = new AnnotationMemberBuilder(name, type);
    configure.accept(builder);
    this.members.add(builder.build());
    return this;
  }

  public AnnotationBuilder member(final String name, final Class<?> type, final Consumer<AnnotationMemberBuilder> configure) {
    return this.member(name, TypeRef.of(type), configure);
  }

  @Override
  public TypeDecl build() {
    return this.build(Optional.empty(), List.of(), List.of(), this.members);
  }
}
