package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.expr.LocalExpr;
import cc.asylum.forgery.expr.ParamExpr;
import cc.asylum.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class Block {

  private final List<Stmt> statements = new ArrayList<>();

  public List<Stmt> statements() {
    return List.copyOf(this.statements);
  }

  public LocalExpr local(final String name, final TypeRef type, final Expr init) {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(type, "type");
    this.statements.add(new LocalDeclStmt(name, type, init, false));
    return new LocalExpr(name, type);
  }

  public LocalExpr local(final String name, final Class<?> type, final Expr init) {
    return this.local(name, TypeRef.of(type), init);
  }

  public LocalExpr local(final String name, final Expr init) {
    Objects.requireNonNull(name, "name");
    this.statements.add(new LocalDeclStmt(name, TypeRef.OBJECT, init, true));
    return new LocalExpr(name, TypeRef.OBJECT);
  }

  public void assign(final Expr target, final Expr value) {
    this.statements.add(new AssignStmt(target, value));
  }

  public void expr(final Expr expression) {
    this.statements.add(new ExprStmt(expression));
  }

  public void invoke(final Expr receiver, final String name, final Expr... args) {
    this.expr(receiver.invoke(name, args));
  }

  public void return_() {
    this.statements.add(new ReturnStmt(null));
  }

  public void return_(final Expr value) {
    this.statements.add(new ReturnStmt(value));
  }

  public void throw_(final Expr value) {
    this.statements.add(new ThrowStmt(value));
  }

  public IfChain if_(final Expr condition, final Consumer<Block> thenBody) {
    final Block thenBlock = consume(thenBody);
    this.statements.add(new IfStmt(condition, thenBlock.statements(), List.of(), List.of()));
    return new IfChain(this.statements, this.statements.size() - 1, condition, thenBlock.statements());
  }

  public void while_(final Expr condition, final Consumer<Block> body) {
    this.statements.add(new WhileStmt(condition, consume(body).statements()));
  }

  public void doWhile(final Consumer<Block> body, final Expr condition) {
    this.statements.add(new DoWhileStmt(consume(body).statements(), condition));
  }

  public void for_(final Consumer<ForBuilder> configure) {
    final ForBuilder builder = new ForBuilder();
    configure.accept(builder);
    this.statements.add(builder.build());
  }

  public void forEach(final TypeRef type, final String name, final Expr iterable, final Consumer<Block> body) {
    this.statements.add(new ForEachStmt(type, name, iterable, consume(body).statements()));
  }

  public void forEach(final Class<?> type, final String name, final Expr iterable, final Consumer<Block> body) {
    this.forEach(TypeRef.of(type), name, iterable, body);
  }

  public void switch_(final Expr selector, final Consumer<SwitchBuilder> configure) {
    final SwitchBuilder builder = new SwitchBuilder(selector);
    configure.accept(builder);
    this.statements.add(builder.buildStmt());
  }

  public void try_(final Consumer<TryBuilder> configure) {
    final TryBuilder builder = new TryBuilder();
    configure.accept(builder);
    this.statements.add(builder.build());
  }

  public void synchronized_(final Expr monitor, final Consumer<Block> body) {
    this.statements.add(new SynchronizedStmt(monitor, consume(body).statements()));
  }

  public void break_() {
    this.statements.add(new BreakStmt(null));
  }

  public void break_(final String label) {
    this.statements.add(new BreakStmt(label));
  }

  public void continue_() {
    this.statements.add(new ContinueStmt(null));
  }

  public void continue_(final String label) {
    this.statements.add(new ContinueStmt(label));
  }

  public void super_(final Expr... args) {
    this.statements.add(new SuperCallStmt(List.of(args)));
  }

  public void this_(final Expr... args) {
    this.statements.add(new ThisCallStmt(List.of(args)));
  }

  public Expr param(final String name) {
    return new ParamExpr(name, TypeRef.OBJECT);
  }

  public Expr this_() {
    return Expr.this_();
  }

  public Expr super_() {
    return Expr.super_();
  }

  public void add(final Stmt stmt) {
    this.statements.add(stmt);
  }

  static Block consume(final Consumer<Block> consumer) {
    final Block block = new Block();
    consumer.accept(block);
    return block;
  }
}
