package io.iridium4j.forgery.member;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.MethodSpec;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.ParameterSpec;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVar;
import io.iridium4j.forgery.stmt.Block;
import io.iridium4j.forgery.stmt.Stmt;
import io.iridium4j.forgery.stmt.Stmts;
import io.iridium4j.forgery.type.ElementSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for a method, constructor or compact constructor.
 *
 * <p>Instances are mutable and not thread-safe; {@link #build()} snapshots the
 * current state into an immutable {@link MethodSpec}. The special name
 * {@code <init>} denotes a constructor.
 */
public final class MethodBuilder extends ElementSupport<MethodBuilder> {

  private final String name;
  private final boolean constructor;
  private boolean compactConstructor;
  private TypeRef returnType = TypeRef.VOID;
  private final List<TypeVar> typeVariables = new ArrayList<>();
  private final List<ParameterSpec> parameters = new ArrayList<>();
  private final List<TypeRef> thrown = new ArrayList<>();
  private List<Stmt> body = List.of();
  private Expr defaultValue;
  private boolean overrides;

  /**
   * Creates a builder for a method with the given name.
   *
   * @param name the method name
   */
  public MethodBuilder(final String name) {
    this(name, false);
  }

  /**
   * Creates a builder for a method or constructor.
   *
   * @param name the method name, or {@code <init>} for a constructor
   * @param constructor whether this is a constructor
   */
  public MethodBuilder(final String name, final boolean constructor) {
    this.name = Names.requireMethodName(name, constructor);
    this.constructor = constructor;
  }

  /**
   * Marks this constructor as a compact canonical constructor.
   *
   * @return this builder for chaining
   */
  public MethodBuilder compact() {
    this.compactConstructor = true;
    return this;
  }

  /**
   * Sets the method return type.
   *
   * @param type the return type
   * @return this builder for chaining
   */
  public MethodBuilder returns(final TypeRef type) {
    this.returnType = type;
    return this;
  }

  /**
   * Sets the method return type.
   *
   * @param type the return type
   * @return this builder for chaining
   */
  public MethodBuilder returns(final Class<?> type) {
    return this.returns(TypeRef.of(type));
  }

  /**
   * Adds an unbounded type variable.
   *
   * @param name the type variable name
   * @return this builder for chaining
   */
  public MethodBuilder typeVariable(final String name) {
    this.typeVariables.add(TypeVar.of(name));
    return this;
  }

  /**
   * Adds a type variable with its bounds.
   *
   * @param typeVar the type variable model
   * @return this builder for chaining
   */
  public MethodBuilder typeVariable(final TypeVar typeVar) {
    this.typeVariables.add(typeVar);
    return this;
  }

  /**
   * Adds a parameter.
   *
   * @param type the parameter type
   * @param name the parameter name
   * @return this builder for chaining
   */
  public MethodBuilder parameter(final TypeRef type, final String name) {
    this.parameters.add(new ParameterBuilder(name, type).build());
    return this;
  }

  /**
   * Adds a parameter.
   *
   * @param type the parameter type
   * @param name the parameter name
   * @return this builder for chaining
   */
  public MethodBuilder parameter(final Class<?> type, final String name) {
    return this.parameter(TypeRef.of(type), name);
  }

  /**
   * Adds a parameter configured through a builder callback.
   *
   * @param type the parameter type
   * @param name the parameter name
   * @param configure callback receiving the parameter builder
   * @return this builder for chaining
   */
  public MethodBuilder parameter(
    final TypeRef type,
    final String name,
    final Consumer<ParameterBuilder> configure) {
    final ParameterBuilder builder = new ParameterBuilder(name, type);
    configure.accept(builder);

    this.parameters.add(builder.build());
    return this;
  }

  /**
   * Adds a parameter configured through a builder callback.
   *
   * @param type the parameter type
   * @param name the parameter name
   * @param configure callback receiving the parameter builder
   * @return this builder for chaining
   */
  public MethodBuilder parameter(
    final Class<?> type,
    final String name,
    final Consumer<ParameterBuilder> configure) {
    return this.parameter(TypeRef.of(type), name, configure);
  }

  /**
   * Adds declared exception types.
   *
   * @param types the thrown exception types
   * @return this builder for chaining
   */
  public MethodBuilder throws_(final TypeRef... types) {
    this.thrown.addAll(List.of(types));
    return this;
  }

  /**
   * Adds declared exception types.
   *
   * @param types the thrown exception types
   * @return this builder for chaining
   */
  public MethodBuilder throws_(final Class<?>... types) {
    for (final Class<?> type : types) {
      this.thrown.add(TypeRef.of(type));
    }
    return this;
  }

  /**
   * Marks this method as overriding a supertype method.
   *
   * @return this builder for chaining
   */
  public MethodBuilder overrides() {
    this.overrides = true;
    return this;
  }

  /**
   * Sets the default value expression for an annotation member.
   *
   * @param value the default value expression
   * @return this builder for chaining
   */
  public MethodBuilder defaultValue(final Expr value) {
    this.defaultValue = value;
    return this;
  }

  /**
   * Sets the method body through a block builder callback.
   *
   * @param configure callback receiving the block builder
   * @return this builder for chaining
   */
  public MethodBuilder body(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.body = Stmts.freeze(block.statements());
    return this;
  }

  /**
   * Builds the method from the current state.
   *
   * @return an immutable method declaration
   */
  public MethodSpec build() {
    return new MethodSpec(
      this.name,
      this.returnType,
      this.modifiers(),
      this.annotations,
      this.javadocOpt(),
      this.typeVariables,
      this.parameters,
      this.thrown,
      this.body,
      this.defaultValue == null ? Optional.empty() : Optional.of(new MethodSpec.ExprDefault(this.defaultValue)),
      this.constructor,
      this.compactConstructor,
      this.overrides
    );
  }
}
