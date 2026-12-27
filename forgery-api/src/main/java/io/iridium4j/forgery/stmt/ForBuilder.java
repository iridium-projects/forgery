package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for a classic {@code for} loop, used by
 * {@link Block#for_}.
 */
public final class ForBuilder {

  private final List<Stmt> init = new ArrayList<>();
  private Expr condition;
  private final List<Stmt> update = new ArrayList<>();
  private List<Stmt> body = List.of();

  /** Appends an initializer statement. */
  public ForBuilder init(final Stmt stmt) {
    this.init.add(stmt);
    return this;
  }

  /** Sets the loop condition. */
  public ForBuilder condition(final Expr condition) {
    this.condition = condition;
    return this;
  }

  /** Appends an update statement. */
  public ForBuilder update(final Stmt stmt) {
    this.update.add(stmt);
    return this;
  }

  /** Populates the loop body from the given callback. */
  public ForBuilder body(final Consumer<Block> body) {
    this.body = Block.consume(body).statements();
    return this;
  }

  /**
   * Builds the configured {@code for} statement.
   *
   * @return the constructed {@link ForStmt}
   */
  ForStmt build() {
    return new ForStmt(this.init, this.condition, this.update, this.body);
  }
}
