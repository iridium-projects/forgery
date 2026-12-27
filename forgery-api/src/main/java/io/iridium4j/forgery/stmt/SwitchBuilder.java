package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.SwitchExpr;
import io.iridium4j.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fluent builder for switch statements and expressions, used by
 * {@link Block#switch_}.
 */
public final class SwitchBuilder {

  private final Expr selector;
  private final List<SwitchCase> cases = new ArrayList<>();

  /**
   * Creates a builder for a switch over the given selector expression.
   *
   * @param selector the switch selector expression
   */
  SwitchBuilder(final Expr selector) {
    this.selector = selector;
  }

  /** Adds a labeled case with a statement body. */
  public SwitchBuilder case_(final Expr label, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(label), null, null, null, Block.consume(body).statements(), null, false));
    return this;
  }

  /** Adds a labeled case that yields a value. */
  public SwitchBuilder case_(final Expr label, final Expr yieldValue) {
    this.cases.add(new SwitchCase(List.of(label), null, null, null, List.of(), yieldValue, false));
    return this;
  }

  /** Adds a type-pattern case with a statement body. */
  public SwitchBuilder casePattern(final TypeRef type, final String name, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), type, name, null, Block.consume(body).statements(), null, false));
    return this;
  }

  /** Adds a guarded type-pattern case with a statement body. */
  public SwitchBuilder casePattern(final TypeRef type, final String name, final Expr guard, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), type, name, guard, Block.consume(body).statements(), null, false));
    return this;
  }

  /** Adds the default case with a statement body. */
  public SwitchBuilder default_(final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), null, null, null, Block.consume(body).statements(), null, true));
    return this;
  }

  /** Adds the default case that yields a value. */
  public SwitchBuilder defaultYield(final Expr value) {
    this.cases.add(new SwitchCase(List.of(), null, null, null, List.of(), value, true));
    return this;
  }

  /**
   * Builds a switch statement from the configured cases.
   *
   * @return the constructed {@link SwitchStmt}
   */
  SwitchStmt buildStmt() {
    return new SwitchStmt(this.selector, this.cases);
  }

  /** Builds a switch expression from the configured cases. */
  public SwitchExpr buildExpr() {
    return new SwitchExpr(this.selector, this.cases);
  }
}
