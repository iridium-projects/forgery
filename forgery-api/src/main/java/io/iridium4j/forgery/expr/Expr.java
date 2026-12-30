package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;

import java.util.List;

/**
 * A sealed hierarchy of Java expression AST nodes.
 *
 * <p>Instances are immutable. Static factory methods create leaf expressions;
 * {@code default} combinator methods build larger expressions on top of an
 * existing receiver. Backends are responsible for parenthesization based on each
 * node's precedence.
 */
public sealed interface Expr
  permits LiteralExpr, NullExpr, ThisExpr, SuperExpr, ClassLitExpr, FieldExpr, StaticFieldExpr, ArrayGetExpr,
  InvokeExpr, InvokeStaticExpr, NewExpr, NewArrayExpr, CastExpr, InstanceOfExpr, LambdaExpr, MethodRefExpr,
  SwitchExpr, TernaryExpr, BinaryExpr, UnaryExpr, LocalExpr, ParamExpr, StringConcatExpr, TemplateExpr {

  /** Creates a boolean literal. */
  static Expr lit(final boolean value) {
    return new LiteralExpr(TypeRef.BOOLEAN, value);
  }

  /** Creates an {@code int} literal. */
  static Expr lit(final int value) {
    return new LiteralExpr(TypeRef.INT, value);
  }

  /** Creates a {@code long} literal. */
  static Expr lit(final long value) {
    return new LiteralExpr(TypeRef.LONG, value);
  }

  /** Creates a {@code float} literal. */
  static Expr lit(final float value) {
    return new LiteralExpr(TypeRef.FLOAT, value);
  }

  /** Creates a {@code double} literal. */
  static Expr lit(final double value) {
    return new LiteralExpr(TypeRef.DOUBLE, value);
  }

  /** Creates a {@code char} literal. */
  static Expr lit(final char value) {
    return new LiteralExpr(TypeRef.CHAR, value);
  }

  /** Creates a string literal with standard escaping. */
  static Expr lit(final String value) {
    return new LiteralExpr(TypeRef.STRING, value);
  }

  /** Creates a string literal rendered as a Java text block. */
  static Expr textBlock(final String value) {
    return new LiteralExpr(TypeRef.STRING, value, true);
  }

  /** Returns the {@code null} literal. */
  static Expr nil() {
    return NullExpr.INSTANCE;
  }

  /** Returns the {@code this} expression. */
  static Expr this_() {
    return ThisExpr.INSTANCE;
  }

  /** Returns the {@code super} expression. */
  static Expr super_() {
    return SuperExpr.INSTANCE;
  }

  /** Creates a class literal ({@code Type.class}) for the given type. */
  static Expr classLit(final TypeRef type) {
    return new ClassLitExpr(type);
  }

  /** Creates a class literal for the given class. */
  static Expr classLit(final Class<?> type) {
    return classLit(TypeRef.of(type));
  }

  /** Creates a static field access expression. */
  static Expr staticField(final TypeRef owner, final String name) {
    return new StaticFieldExpr(owner, name);
  }

  /** Creates a static field access on the given class. */
  static Expr staticField(final Class<?> owner, final String name) {
    return staticField(TypeRef.of(owner), name);
  }

  /** Creates a {@code new} instance expression with the given arguments. */
  static Expr new_(final TypeRef type, final Expr... args) {
    return new NewExpr(type, List.of(args));
  }

  /** Creates a {@code new} instance expression for the given class. */
  static Expr new_(final Class<?> type, final Expr... args) {
    return new_(TypeRef.of(type), args);
  }

  /** Creates an array of the component type with the given size. */
  static Expr newArray(final TypeRef component, final Expr size) {
    return new NewArrayExpr(component, size, List.of());
  }

  /** Creates an array initializer with the given element values. */
  static Expr newArray(final TypeRef component, final Expr... values) {
    return new NewArrayExpr(component, null, List.of(values));
  }

  /** Creates a static method invocation. */
  static Expr invokeStatic(final TypeRef owner, final String name, final Expr... args) {
    return new InvokeStaticExpr(owner, name, List.of(args));
  }

  /** Creates a static method invocation on the given class. */
  static Expr invokeStatic(final Class<?> owner, final String name, final Expr... args) {
    return invokeStatic(TypeRef.of(owner), name, args);
  }

  /** Creates a lambda with an expression body and no parameter types. */
  static Expr lambda(final List<String> parameters, final Expr body) {
    return new LambdaExpr(parameters, body, List.of());
  }

  /** Creates a method reference of the form {@code Owner::name}. */
  static Expr methodRef(final TypeRef owner, final String name) {
    return new MethodRefExpr(null, owner, name);
  }

  /** Creates a method reference of the form {@code receiver::name}. */
  static Expr methodRef(final Expr receiver, final String name) {
    return new MethodRefExpr(receiver, null, name);
  }

  /** Creates a parameterized code template expression ({@code $T}, {@code $S}, {@code $N}, {@code $L}, {@code $$}). */
  static Expr template(final String format, final Object... args) {
    return TemplateExpr.of(format, args);
  }

  /** Accesses the named field on this expression. */
  default Expr field(final String name) {
    return new FieldExpr(this, name);
  }

  /** Reads the element at {@code index} from this array expression. */
  default Expr arrayGet(final Expr index) {
    return new ArrayGetExpr(this, index);
  }

  /** Invokes the named method on this expression. */
  default Expr invoke(final String name, final Expr... args) {
    return new InvokeExpr(this, name, List.of(args));
  }

  /** Casts this expression to the given type. */
  default Expr cast(final TypeRef type) {
    return new CastExpr(type, this);
  }

  /** Casts this expression to the given class. */
  default Expr cast(final Class<?> type) {
    return this.cast(TypeRef.of(type));
  }

  /** Builds an {@code instanceof} test against the given type. */
  default Expr instanceOf(final TypeRef type) {
    return new InstanceOfExpr(this, type, null);
  }

  /** Builds a pattern-matching {@code instanceof} with a binding variable. */
  default Expr instanceOf(final TypeRef type, final String binding) {
    return new InstanceOfExpr(this, type, binding);
  }

  /** Builds an equality comparison ({@code ==}). */
  default Expr eq(final Expr other) {
    return new BinaryExpr(BinaryOp.EQ, this, other);
  }

  /** Builds an inequality comparison ({@code !=}). */
  default Expr ne(final Expr other) {
    return new BinaryExpr(BinaryOp.NE, this, other);
  }

  /** Builds a less-than comparison ({@code <}). */
  default Expr lt(final Expr other) {
    return new BinaryExpr(BinaryOp.LT, this, other);
  }

  /** Builds a less-than-or-equal comparison ({@code <=}). */
  default Expr le(final Expr other) {
    return new BinaryExpr(BinaryOp.LE, this, other);
  }

  /** Builds a greater-than comparison ({@code >}). */
  default Expr gt(final Expr other) {
    return new BinaryExpr(BinaryOp.GT, this, other);
  }

  /** Builds a greater-than-or-equal comparison ({@code >=}). */
  default Expr ge(final Expr other) {
    return new BinaryExpr(BinaryOp.GE, this, other);
  }

  /** Builds a logical AND ({@code &&}). */
  default Expr and(final Expr other) {
    return new BinaryExpr(BinaryOp.AND, this, other);
  }

  /** Builds a logical OR ({@code ||}). */
  default Expr or(final Expr other) {
    return new BinaryExpr(BinaryOp.OR, this, other);
  }

  /** Builds a logical negation ({@code !}). */
  default Expr not() {
    return new UnaryExpr(UnaryOp.NOT, this);
  }

  /** Builds an addition ({@code +}). */
  default Expr plus(final Expr other) {
    return new BinaryExpr(BinaryOp.PLUS, this, other);
  }

  /** Builds a subtraction ({@code -}). */
  default Expr minus(final Expr other) {
    return new BinaryExpr(BinaryOp.MINUS, this, other);
  }

  /** Builds a multiplication ({@code *}). */
  default Expr times(final Expr other) {
    return new BinaryExpr(BinaryOp.TIMES, this, other);
  }

  /** Builds a division ({@code /}). */
  default Expr div(final Expr other) {
    return new BinaryExpr(BinaryOp.DIV, this, other);
  }

  /** Builds a remainder ({@code %}). */
  default Expr rem(final Expr other) {
    return new BinaryExpr(BinaryOp.REM, this, other);
  }

  /** Builds an arithmetic negation ({@code -}). */
  default Expr negate() {
    return new UnaryExpr(UnaryOp.NEGATE, this);
  }

  /** Concatenates this expression with {@code other} as strings. */
  default Expr concat(final Expr other) {
    return new StringConcatExpr(this, other);
  }

  /** Builds a conditional expression ({@code cond ? then : else}). */
  default Expr ternary(final Expr thenExpr, final Expr elseExpr) {
    return new TernaryExpr(this, thenExpr, elseExpr);
  }
}
