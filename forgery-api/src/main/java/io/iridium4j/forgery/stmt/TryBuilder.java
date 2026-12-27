package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for a {@code try} statement, used by {@link Block#try_}.
 */
public final class TryBuilder {

  private final List<TryStmt.Resource> resources = new ArrayList<>();
  private List<Stmt> body = List.of();
  private final List<TryStmt.CatchClause> catches = new ArrayList<>();
  private List<Stmt> finallyBody = List.of();

  /** Declares a try-with-resources variable of the given type. */
  public TryBuilder resource(final TypeRef type, final String name, final Expr initializer) {
    this.resources.add(new TryStmt.Resource(type, name, initializer));
    return this;
  }

  /** Declares a try-with-resources variable of the given class. */
  public TryBuilder resource(final Class<?> type, final String name, final Expr initializer) {
    return this.resource(TypeRef.of(type), name, initializer);
  }

  /** Populates the try body from the given callback. */
  public TryBuilder body(final Consumer<Block> body) {
    this.body = Block.consume(body).statements();
    return this;
  }

  /** Adds a catch clause for the given type. */
  public TryBuilder catch_(final TypeRef type, final String name, final Consumer<Block> body) {
    this.catches.add(new TryStmt.CatchClause(type, name, Block.consume(body).statements()));
    return this;
  }

  /** Adds a catch clause for the given class. */
  public TryBuilder catch_(final Class<?> type, final String name, final Consumer<Block> body) {
    return this.catch_(TypeRef.of(type), name, body);
  }

  /** Populates the {@code finally} body from the given callback. */
  public TryBuilder finally_(final Consumer<Block> body) {
    this.finallyBody = Block.consume(body).statements();
    return this;
  }

  /**
   * Builds the configured {@code try} statement.
   *
   * @return the constructed {@link TryStmt}
   */
  TryStmt build() {
    return new TryStmt(this.resources, this.body, this.catches, this.finallyBody);
  }
}
