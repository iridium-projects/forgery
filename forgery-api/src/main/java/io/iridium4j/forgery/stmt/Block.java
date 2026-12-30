package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.LocalExpr;
import io.iridium4j.forgery.expr.ParamExpr;
import io.iridium4j.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A mutable builder for a sequence of statements, used to configure bodies.
 *
 * <p>Methods append statements in call order. Use {@link #statements()} to read
 * an immutable snapshot.
 */
public final class Block {

  private final List<Stmt> statements = new ArrayList<>();

  /** Returns an immutable snapshot of the accumulated statements. */
  public List<Stmt> statements() {
    return List.copyOf(this.statements);
  }

  /**
   * Declares a typed local variable and returns a reference to it.
   *
   * @param name the variable name
   * @param type the declared type
   * @param init the initializer expression
   * @return an expression referring to the new local
   */
  public LocalExpr local(final String name, final TypeRef type, final Expr init) {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(type, "type");
    this.statements.add(new LocalDeclStmt(name, type, init, false));
    return new LocalExpr(name, type);
  }

  /** Declares a typed local variable for the given class. */
  public LocalExpr local(final String name, final Class<?> type, final Expr init) {
    return this.local(name, TypeRef.of(type), init);
  }

  /** Declares an inferred ({@code var}) local variable and references it. */
  public LocalExpr local(final String name, final Expr init) {
    Objects.requireNonNull(name, "name");
    this.statements.add(new LocalDeclStmt(name, TypeRef.OBJECT, init, true));
    return new LocalExpr(name, TypeRef.OBJECT);
  }

  /** Appends an assignment of {@code value} to {@code target}. */
  public void assign(final Expr target, final Expr value) {
    this.statements.add(new AssignStmt(target, value));
  }

  /** Appends the given expression as a statement. */
  public void expr(final Expr expression) {
    this.statements.add(new ExprStmt(expression));
  }

  /** Appends a parameterized code template expression as a statement. */
  public void template(final String format, final Object... args) {
    this.expr(Expr.template(format, args));
  }

  /** Appends a method invocation statement on {@code receiver}. */
  public void invoke(final Expr receiver, final String name, final Expr... args) {
    this.expr(receiver.invoke(name, args));
  }

  /** Appends a bare {@code return}. */
  public void return_() {
    this.statements.add(new ReturnStmt(null));
  }

  /** Appends a {@code return} of the given value. */
  public void return_(final Expr value) {
    this.statements.add(new ReturnStmt(value));
  }

  /** Appends a {@code throw} of the given value. */
  public void throw_(final Expr value) {
    this.statements.add(new ThrowStmt(value));
  }

  /**
   * Appends an {@code if} statement and returns a chain for {@code else if}
   * and {@code else} clauses.
   *
   * @param condition the branch condition
   * @param thenBody callback populating the {@code then} body
   * @return a chain for appending further clauses
   */
  public IfChain if_(final Expr condition, final Consumer<Block> thenBody) {
    final Block thenBlock = consume(thenBody);
    this.statements.add(new IfStmt(condition, thenBlock.statements(), List.of(), List.of()));
    return new IfChain(this.statements, this.statements.size() - 1, condition, thenBlock.statements());
  }

  /** Appends a {@code while} loop. */
  public void while_(final Expr condition, final Consumer<Block> body) {
    this.statements.add(new WhileStmt(condition, consume(body).statements()));
  }

  /** Appends a {@code do-while} loop. */
  public void doWhile(final Consumer<Block> body, final Expr condition) {
    this.statements.add(new DoWhileStmt(consume(body).statements(), condition));
  }

  /** Appends a classic {@code for} loop configured by the callback. */
  public void for_(final Consumer<ForBuilder> configure) {
    final ForBuilder builder = new ForBuilder();
    configure.accept(builder);
    this.statements.add(builder.build());
  }

  /** Appends an enhanced {@code for} loop over {@code iterable}. */
  public void forEach(final TypeRef type, final String name, final Expr iterable, final Consumer<Block> body) {
    this.statements.add(new ForEachStmt(type, name, iterable, consume(body).statements()));
  }

  /** Appends an enhanced {@code for} loop with a class-typed element. */
  public void forEach(final Class<?> type, final String name, final Expr iterable, final Consumer<Block> body) {
    this.forEach(TypeRef.of(type), name, iterable, body);
  }

  /** Appends a {@code switch} statement configured by the callback. */
  public void switch_(final Expr selector, final Consumer<SwitchBuilder> configure) {
    final SwitchBuilder builder = new SwitchBuilder(selector);
    configure.accept(builder);
    this.statements.add(builder.buildStmt());
  }

  /** Appends a {@code try} statement configured by the callback. */
  public void try_(final Consumer<TryBuilder> configure) {
    final TryBuilder builder = new TryBuilder();
    configure.accept(builder);
    this.statements.add(builder.build());
  }

  /** Appends a {@code synchronized} block over the given monitor. */
  public void synchronized_(final Expr monitor, final Consumer<Block> body) {
    this.statements.add(new SynchronizedStmt(monitor, consume(body).statements()));
  }

  /** Appends an unlabeled {@code break}. */
  public void break_() {
    this.statements.add(new BreakStmt(null));
  }

  /** Appends a labeled {@code break}. */
  public void break_(final String label) {
    this.statements.add(new BreakStmt(label));
  }

  /** Appends an unlabeled {@code continue}. */
  public void continue_() {
    this.statements.add(new ContinueStmt(null));
  }

  /** Appends a labeled {@code continue}. */
  public void continue_(final String label) {
    this.statements.add(new ContinueStmt(label));
  }

  /** Appends an explicit constructor invocation, {@code super(args...)}. */
  public void super_(final Expr... args) {
    this.statements.add(new SuperCallStmt(List.of(args)));
  }

  /** Appends an explicit constructor invocation, {@code this(args...)}. */
  public void this_(final Expr... args) {
    this.statements.add(new ThisCallStmt(List.of(args)));
  }

  /** Returns an untyped parameter reference for the given name. */
  public Expr param(final String name) {
    return new ParamExpr(name, TypeRef.OBJECT);
  }

  /** Returns the {@code this} expression. */
  public Expr this_() {
    return Expr.this_();
  }

  /** Returns the {@code super} expression. */
  public Expr super_() {
    return Expr.super_();
  }

  /** Appends an already-built statement. */
  public void add(final Stmt stmt) {
    this.statements.add(stmt);
  }

  /**
   * Creates a new block, populates it using the given consumer, and returns it.
   *
   * @param consumer callback that populates the block
   * @return the populated block
   */
  static Block consume(final Consumer<Block> consumer) {
    final Block block = new Block();
    consumer.accept(block);
    return block;
  }
}
