package io.iridium4j.forgery.type;

import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.member.FieldBuilder;
import io.iridium4j.forgery.member.MethodBuilder;
import io.iridium4j.forgery.model.AnnotationMemberSpec;
import io.iridium4j.forgery.model.EnumConstantSpec;
import io.iridium4j.forgery.model.FieldSpec;
import io.iridium4j.forgery.model.MethodSpec;
import io.iridium4j.forgery.model.RecordComponentSpec;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVar;
import io.iridium4j.forgery.stmt.Block;
import io.iridium4j.forgery.stmt.Stmt;
import io.iridium4j.forgery.stmt.Stmts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Base builder for all Java type declarations.
 *
 * <p>Subclasses configure the shape of the declaration (class, interface,
 * record, enum or annotation) and inherit the fluent methods for type
 * variables, members, nested types and initializer blocks. Instances are
 * mutable and not thread-safe; {@link #build()} snapshots the current state.
 *
 * @param <This> the concrete builder type
 */
public abstract class TypeBuilder<This extends TypeBuilder<This>> extends ElementSupport<This> {

  /** The declaration kind. */
  protected final TypeKind kind;
  /** The validated declaration name. */
  protected final String name;
  /** The declared type variables. */
  protected final List<TypeVar> typeVariables = new ArrayList<>();
  /** The implemented or extended interfaces. */
  protected final List<TypeRef> superinterfaces = new ArrayList<>();
  /** The permitted subtypes for a sealed declaration. */
  protected final List<TypeRef> permitted = new ArrayList<>();
  /** The declared fields. */
  protected final List<FieldSpec> fields = new ArrayList<>();
  /** The declared methods. */
  protected final List<MethodSpec> methods = new ArrayList<>();
  /** The nested type declarations. */
  protected final List<TypeDecl> nested = new ArrayList<>();
  /** The statements of the static initializer. */
  protected final List<Stmt> staticInitializer = new ArrayList<>();
  /** The statements of the instance initializer. */
  protected final List<Stmt> instanceInitializer = new ArrayList<>();

  /**
   * Creates a builder for a declaration of the given kind and name.
   *
   * @param kind the declaration kind
   * @param name the type name
   */
  protected TypeBuilder(final TypeKind kind, final String name) {
    this.kind = kind;
    this.name = Names.requireTypeIdentifier(name);
  }

  /**
   * Adds an unbounded type variable.
   *
   * @param name the type variable name
   * @return this builder for chaining
   */
  public This typeVariable(final String name) {
    this.typeVariables.add(TypeVar.of(name));
    return this.self();
  }

  /**
   * Adds a type variable with its bounds.
   *
   * @param typeVar the type variable model
   * @return this builder for chaining
   */
  public This typeVariable(final TypeVar typeVar) {
    this.typeVariables.add(typeVar);
    return this.self();
  }

  /**
   * Adds a superinterface.
   *
   * @param type the superinterface type
   * @return this builder for chaining
   */
  public This implements_(final TypeRef type) {
    this.superinterfaces.add(type);
    return this.self();
  }

  /**
   * Adds a superinterface.
   *
   * @param type the superinterface type
   * @return this builder for chaining
   */
  public This implements_(final Class<?> type) {
    return this.implements_(TypeRef.of(type));
  }

  /**
   * Adds a permitted subclass for a sealed type.
   *
   * @param type the permitted subtype
   * @return this builder for chaining
   */
  public This permits(final TypeRef type) {
    this.permitted.add(type);
    return this.self();
  }

  /**
   * Adds a permitted subclass for a sealed type.
   *
   * @param type the permitted subtype
   * @return this builder for chaining
   */
  public This permits(final Class<?> type) {
    return this.permits(TypeRef.of(type));
  }

  /**
   * Adds a permitted subclass for a sealed type.
   *
   * @param name the permitted subtype name
   * @return this builder for chaining
   */
  public This permits(final String name) {
    return this.permits(TypeRef.of(name));
  }

  /**
   * Adds a method configured through a builder callback.
   *
   * @param name the method name
   * @param configure callback receiving the method builder
   * @return this builder for chaining
   */
  public This method(final String name, final Consumer<MethodBuilder> configure) {
    final MethodBuilder builder = new MethodBuilder(name);
    configure.accept(builder);
    this.methods.add(builder.build());
    return this.self();
  }

  /**
   * Adds a field configured through a builder callback.
   *
   * @param type the field type
   * @param name the field name
   * @param configure callback receiving the field builder
   * @return this builder for chaining
   */
  public This field(final TypeRef type, final String name, final Consumer<FieldBuilder> configure) {
    final FieldBuilder builder = new FieldBuilder(name, type);
    configure.accept(builder);
    this.fields.add(builder.build());
    return this.self();
  }

  /**
   * Adds a field configured through a builder callback.
   *
   * @param type the field type
   * @param name the field name
   * @param configure callback receiving the field builder
   * @return this builder for chaining
   */
  public This field(final Class<?> type, final String name, final Consumer<FieldBuilder> configure) {
    return this.field(TypeRef.of(type), name, configure);
  }

  /**
   * Adds a field with no modifiers or initializer.
   *
   * @param type the field type
   * @param name the field name
   * @return this builder for chaining
   */
  public This field(final TypeRef type, final String name) {
    this.fields.add(new FieldBuilder(name, type).build());
    return this.self();
  }

  /**
   * Adds a field with no modifiers or initializer.
   *
   * @param type the field type
   * @param name the field name
   * @return this builder for chaining
   */
  public This field(final Class<?> type, final String name) {
    return this.field(TypeRef.of(type), name);
  }

  /**
   * Adds a nested class configured through a builder callback.
   *
   * @param name the nested class name
   * @param configure callback receiving the nested builder
   * @return this builder for chaining
   */
  public This nestedClass(final String name, final Consumer<ClassBuilder> configure) {
    final ClassBuilder builder = new ClassBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  /**
   * Adds a nested interface configured through a builder callback.
   *
   * @param name the nested interface name
   * @param configure callback receiving the nested builder
   * @return this builder for chaining
   */
  public This nestedInterface(final String name, final Consumer<InterfaceBuilder> configure) {
    final InterfaceBuilder builder = new InterfaceBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  /**
   * Adds a nested record configured through a builder callback.
   *
   * @param name the nested record name
   * @param configure callback receiving the nested builder
   * @return this builder for chaining
   */
  public This nestedRecord(final String name, final Consumer<RecordBuilder> configure) {
    final RecordBuilder builder = new RecordBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  /**
   * Adds a nested enum configured through a builder callback.
   *
   * @param name the nested enum name
   * @param configure callback receiving the nested builder
   * @return this builder for chaining
   */
  public This nestedEnum(final String name, final Consumer<EnumBuilder> configure) {
    final EnumBuilder builder = new EnumBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  /**
   * Adds a nested annotation configured through a builder callback.
   *
   * @param name the nested annotation name
   * @param configure callback receiving the nested builder
   * @return this builder for chaining
   */
  public This nestedAnnotation(final String name, final Consumer<AnnotationBuilder> configure) {
    final AnnotationBuilder builder = new AnnotationBuilder(name);
    configure.accept(builder);
    this.nested.add(builder.build());
    return this.self();
  }

  /**
   * Adds a static initializer block.
   *
   * @param configure callback receiving the block builder
   * @return this builder for chaining
   */
  public This staticInitializer(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.staticInitializer.addAll(Stmts.freeze(block.statements()));
    return this.self();
  }

  /**
   * Adds an instance initializer block.
   *
   * @param configure callback receiving the block builder
   * @return this builder for chaining
   */
  public This initializer(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.instanceInitializer.addAll(Stmts.freeze(block.statements()));
    return this.self();
  }

  /**
   * Creates a source file containing this type in the given package.
   *
   * @param packageName the target package
   * @return a source file containing the built type
   */
  public SourceFile inPackage(final String packageName) {
    return new SourceFile(packageName, List.of(this.build()), List.of(), Optional.empty(), false);
  }

  /**
   * Builds the type declaration from the current state.
   *
   * @return an immutable type declaration
   */
  public abstract TypeDecl build();

  /**
   * Builds a declaration by combining the shared state with the
   * kind-specific pieces supplied by the subclass.
   *
   * @param superclass the optional superclass for class declarations
   * @param recordComponents the record components, if any
   * @param enumConstants the enum constants, if any
   * @param annotationMembers the annotation members, if any
   * @return an immutable type declaration
   */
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
