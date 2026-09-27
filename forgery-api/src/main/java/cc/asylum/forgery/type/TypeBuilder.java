package cc.asylum.forgery.type;

import cc.asylum.forgery.SourceFile;
import cc.asylum.forgery.member.FieldBuilder;
import cc.asylum.forgery.member.MethodBuilder;
import cc.asylum.forgery.model.AnnotationMemberSpec;
import cc.asylum.forgery.model.EnumConstantSpec;
import cc.asylum.forgery.model.FieldSpec;
import cc.asylum.forgery.model.MethodSpec;
import cc.asylum.forgery.model.RecordComponentSpec;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeKind;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.model.TypeVar;
import cc.asylum.forgery.stmt.Block;
import cc.asylum.forgery.stmt.Stmt;
import cc.asylum.forgery.stmt.Stmts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public abstract class TypeBuilder<This extends TypeBuilder<This>> extends ElementSupport<This> {

  protected final TypeKind kind;
  protected final String name;
  protected final List<TypeVar> typeVariables = new ArrayList<>();
  protected final List<TypeRef> superinterfaces = new ArrayList<>();
  protected final List<TypeRef> permitted = new ArrayList<>();
  protected final List<FieldSpec> fields = new ArrayList<>();
  protected final List<MethodSpec> methods = new ArrayList<>();
  protected final List<TypeDecl> nested = new ArrayList<>();
  protected final List<Stmt> staticInitializer = new ArrayList<>();
  protected final List<Stmt> instanceInitializer = new ArrayList<>();

  protected TypeBuilder(final TypeKind kind, final String name) {
    this.kind = kind;
    this.name = Names.requireIdentifier(name);
  }

  public This typeVariable(final String name) {
    this.typeVariables.add(TypeVar.of(name));
    return this.self();
  }

  public This typeVariable(final TypeVar typeVar) {
    this.typeVariables.add(typeVar);
    return this.self();
  }

  public This implements_(final TypeRef type) {
    this.superinterfaces.add(type);
    return this.self();
  }

  public This implements_(final Class<?> type) {
    return this.implements_(TypeRef.of(type));
  }

  public This permits(final TypeRef type) {
    this.permitted.add(type);
    return this.self();
  }

  public This permits(final Class<?> type) {
    return this.permits(TypeRef.of(type));
  }

  public This permits(final String name) {
    return this.permits(TypeRef.of(name));
  }

  public This method(final String name, final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder(name);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this.self();
  }

  public This field(final TypeRef type, final String name, final Consumer<FieldBuilder> configure) {
    final FieldBuilder builder = new FieldBuilder(name, type);
    configure.accept(builder);
    this.fields.add(builder.build());
    return this.self();
  }

  public This field(final Class<?> type, final String name, final Consumer<FieldBuilder> configure) {
    return this.field(TypeRef.of(type), name, configure);
  }

  public This field(final TypeRef type, final String name) {
    this.fields.add(new FieldBuilder(name, type).build());
    return this.self();
  }

  public This field(final Class<?> type, final String name) {
    return this.field(TypeRef.of(type), name);
  }

  public This nestedClass(final String name, final Consumer<ClassBuilder> configure) {
    final ClassBuilder builder = new ClassBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  public This nestedInterface(final String name, final Consumer<InterfaceBuilder> configure) {
    final InterfaceBuilder builder = new InterfaceBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  public This nestedRecord(final String name, final Consumer<RecordBuilder> configure) {
    final RecordBuilder builder = new RecordBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  public This nestedEnum(final String name, final Consumer<EnumBuilder> configure) {
    final EnumBuilder builder = new EnumBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  public This nestedAnnotation(final String name, final Consumer<AnnotationBuilder> configure) {
    final AnnotationBuilder builder = new AnnotationBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  public This staticInitializer(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.staticInitializer.addAll(Stmts.freeze(block.statements()));
    return this.self();
  }

  public This initializer(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.instanceInitializer.addAll(Stmts.freeze(block.statements()));
    return this.self();
  }

  public SourceFile inPackage(final String packageName) {
    return new SourceFile(packageName, List.of(this.build()), List.of(), Optional.empty(), false);
  }

  public abstract TypeDecl build();

  protected TypeDecl build(
      final Optional<TypeRef> superclass,
      final List<RecordComponentSpec> recordComponents,
      final List<EnumConstantSpec> enumConstants,
      final List<AnnotationMemberSpec> annotationMembers
  ) {
    return new TypeDecl(
        this.kind,
        this.name,
        this.modifiers(),
        this.annotations,
        this.javadocOpt(),
        this.typeVariables,
        superclass,
        this.superinterfaces,
        this.permitted,
        this.fields,
        this.methods,
        recordComponents,
        enumConstants,
        annotationMembers,
        this.nested,
        this.staticInitializer,
        this.instanceInitializer
    );
  }
}
