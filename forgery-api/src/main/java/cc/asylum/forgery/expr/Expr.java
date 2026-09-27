package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.TypeRef;

import java.util.List;

public sealed interface Expr
  permits LiteralExpr, NullExpr, ThisExpr, SuperExpr, ClassLitExpr, FieldExpr, StaticFieldExpr, ArrayGetExpr,
  InvokeExpr, InvokeStaticExpr, NewExpr, NewArrayExpr, CastExpr, InstanceOfExpr, LambdaExpr, MethodRefExpr,
  SwitchExpr, TernaryExpr, BinaryExpr, UnaryExpr, LocalExpr, ParamExpr, StringConcatExpr {

  static Expr lit(final boolean value) {
    return new LiteralExpr(TypeRef.BOOLEAN, value);
  }

  static Expr lit(final int value) {
    return new LiteralExpr(TypeRef.INT, value);
  }

  static Expr lit(final long value) {
    return new LiteralExpr(TypeRef.LONG, value);
  }

  static Expr lit(final float value) {
    return new LiteralExpr(TypeRef.FLOAT, value);
  }

  static Expr lit(final double value) {
    return new LiteralExpr(TypeRef.DOUBLE, value);
  }

  static Expr lit(final char value) {
    return new LiteralExpr(TypeRef.CHAR, value);
  }

  static Expr lit(final String value) {
    return new LiteralExpr(TypeRef.STRING, value);
  }

  static Expr textBlock(final String value) {
    return new LiteralExpr(TypeRef.STRING, value, true);
  }

  static Expr nil() {
    return NullExpr.INSTANCE;
  }

  static Expr this_() {
    return ThisExpr.INSTANCE;
  }

  static Expr super_() {
    return SuperExpr.INSTANCE;
  }

  static Expr classLit(final TypeRef type) {
    return new ClassLitExpr(type);
  }

  static Expr classLit(final Class<?> type) {
    return classLit(TypeRef.of(type));
  }

  static Expr staticField(final TypeRef owner, final String name) {
    return new StaticFieldExpr(owner, name);
  }

  static Expr staticField(final Class<?> owner, final String name) {
    return staticField(TypeRef.of(owner), name);
  }

  static Expr new_(final TypeRef type, final Expr... args) {
    return new NewExpr(type, List.of(args));
  }

  static Expr new_(final Class<?> type, final Expr... args) {
    return new_(TypeRef.of(type), args);
  }

  static Expr newArray(final TypeRef component, final Expr size) {
    return new NewArrayExpr(component, size, List.of());
  }

  static Expr newArray(final TypeRef component, final Expr... values) {
    return new NewArrayExpr(component, null, List.of(values));
  }

  static Expr invokeStatic(final TypeRef owner, final String name, final Expr... args) {
    return new InvokeStaticExpr(owner, name, List.of(args));
  }

  static Expr invokeStatic(final Class<?> owner, final String name, final Expr... args) {
    return invokeStatic(TypeRef.of(owner), name, args);
  }

  static Expr lambda(final List<String> parameters, final Expr body) {
    return new LambdaExpr(parameters, body, List.of());
  }

  static Expr methodRef(final TypeRef owner, final String name) {
    return new MethodRefExpr(null, owner, name);
  }

  static Expr methodRef(final Expr receiver, final String name) {
    return new MethodRefExpr(receiver, null, name);
  }

  default Expr field(final String name) {
    return new FieldExpr(this, name);
  }

  default Expr arrayGet(final Expr index) {
    return new ArrayGetExpr(this, index);
  }

  default Expr invoke(final String name, final Expr... args) {
    return new InvokeExpr(this, name, List.of(args));
  }

  default Expr cast(final TypeRef type) {
    return new CastExpr(type, this);
  }

  default Expr cast(final Class<?> type) {
    return this.cast(TypeRef.of(type));
  }

  default Expr instanceOf(final TypeRef type) {
    return new InstanceOfExpr(this, type, null);
  }

  default Expr instanceOf(final TypeRef type, final String binding) {
    return new InstanceOfExpr(this, type, binding);
  }

  default Expr eq(final Expr other) {
    return new BinaryExpr(BinaryOp.EQ, this, other);
  }

  default Expr ne(final Expr other) {
    return new BinaryExpr(BinaryOp.NE, this, other);
  }

  default Expr lt(final Expr other) {
    return new BinaryExpr(BinaryOp.LT, this, other);
  }

  default Expr le(final Expr other) {
    return new BinaryExpr(BinaryOp.LE, this, other);
  }

  default Expr gt(final Expr other) {
    return new BinaryExpr(BinaryOp.GT, this, other);
  }

  default Expr ge(final Expr other) {
    return new BinaryExpr(BinaryOp.GE, this, other);
  }

  default Expr and(final Expr other) {
    return new BinaryExpr(BinaryOp.AND, this, other);
  }

  default Expr or(final Expr other) {
    return new BinaryExpr(BinaryOp.OR, this, other);
  }

  default Expr not() {
    return new UnaryExpr(UnaryOp.NOT, this);
  }

  default Expr plus(final Expr other) {
    return new BinaryExpr(BinaryOp.PLUS, this, other);
  }

  default Expr minus(final Expr other) {
    return new BinaryExpr(BinaryOp.MINUS, this, other);
  }

  default Expr times(final Expr other) {
    return new BinaryExpr(BinaryOp.TIMES, this, other);
  }

  default Expr div(final Expr other) {
    return new BinaryExpr(BinaryOp.DIV, this, other);
  }

  default Expr rem(final Expr other) {
    return new BinaryExpr(BinaryOp.REM, this, other);
  }

  default Expr negate() {
    return new UnaryExpr(UnaryOp.NEGATE, this);
  }

  default Expr concat(final Expr other) {
    return new StringConcatExpr(this, other);
  }

  default Expr ternary(final Expr thenExpr, final Expr elseExpr) {
    return new TernaryExpr(this, thenExpr, elseExpr);
  }
}
