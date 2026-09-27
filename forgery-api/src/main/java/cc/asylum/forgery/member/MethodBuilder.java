package cc.asylum.forgery.member;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.MethodSpec;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.ParameterSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.model.TypeVar;
import cc.asylum.forgery.stmt.Block;
import cc.asylum.forgery.stmt.Stmt;
import cc.asylum.forgery.stmt.Stmts;
import cc.asylum.forgery.type.ElementSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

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

  public MethodBuilder(final String name) {
    this(name, false);
  }

  public MethodBuilder(final String name, final boolean constructor) {
    this.name = Names.requireMethodName(name, constructor);
    this.constructor = constructor;
  }

  public MethodBuilder compact() {
    this.compactConstructor = true;
    return this;
  }

  public MethodBuilder returns(final TypeRef type) {
    this.returnType = type;
    return this;
  }

  public MethodBuilder returns(final Class<?> type) {
    return this.returns(TypeRef.of(type));
  }

  public MethodBuilder typeVariable(final String name) {
    this.typeVariables.add(TypeVar.of(name));
    return this;
  }

  public MethodBuilder typeVariable(final TypeVar typeVar) {
    this.typeVariables.add(typeVar);
    return this;
  }

  public MethodBuilder parameter(final TypeRef type, final String name) {
    this.parameters.add(new ParameterBuilder(name, type).build());
    return this;
  }

  public MethodBuilder parameter(final Class<?> type, final String name) {
    return this.parameter(TypeRef.of(type), name);
  }

  public MethodBuilder parameter(
    final TypeRef type,
    final String name,
    final Consumer<ParameterBuilder> configure) {
    final ParameterBuilder builder = new ParameterBuilder(name, type);
    configure.accept(builder);

    this.parameters.add(builder.build());
    return this;
  }

  public MethodBuilder parameter(
    final Class<?> type,
    final String name,
    final Consumer<ParameterBuilder> configure) {
    return this.parameter(TypeRef.of(type), name, configure);
  }

  public MethodBuilder throws_(final TypeRef... types) {
    this.thrown.addAll(List.of(types));
    return this;
  }

  public MethodBuilder throws_(final Class<?>... types) {
    for (final Class<?> type : types) {
      this.thrown.add(TypeRef.of(type));
    }
    return this;
  }

  public MethodBuilder overrides() {
    this.overrides = true;
    return this;
  }

  public MethodBuilder defaultValue(final Expr value) {
    this.defaultValue = value;
    return this;
  }

  public MethodBuilder body(final Consumer<Block> configure) {
    final Block block = new Block();
    configure.accept(block);
    this.body = Stmts.freeze(block.statements());
    return this;
  }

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
