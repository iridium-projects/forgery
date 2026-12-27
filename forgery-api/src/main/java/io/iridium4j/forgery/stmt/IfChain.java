package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A fluent chain for adding {@code else if} and {@code else} clauses to an
 * {@code if} statement created by {@link Block#if_}.
 *
 * <p>Each mutator rewrites the originating statement in place, so the chain
 * reflects subsequent calls.
 */
public final class IfChain {

  private final List<Stmt> statements;
  private final int index;
  private final Expr condition;
  private final List<Stmt> thenBranch;
  private final List<IfStmt.ElseIf> elseIfs = new ArrayList<>();
  private List<Stmt> elseBranch = List.of();

  /**
   * Creates a chain tracking an {@code if} statement in the enclosing statement list.
   *
   * @param statements the enclosing mutable statement list
   * @param index      the index of the {@code if} statement to rewrite in place
   * @param condition  the initial branch condition
   * @param thenBranch the statements of the {@code then} branch
   */
  IfChain(
      final List<Stmt> statements,
      final int index,
      final Expr condition,
      final List<Stmt> thenBranch
  ) {
    this.statements = statements;
    this.index = index;
    this.condition = condition;
    this.thenBranch = thenBranch;
    this.replace();
  }

  /** Adds an {@code else if} clause with the given condition and body. */
  public IfChain elseIf(final Expr condition, final Consumer<Block> body) {
    this.elseIfs.add(new IfStmt.ElseIf(condition, Block.consume(body).statements()));
    this.replace();
    return this;
  }

  /** Adds a final {@code else} clause with the given body. */
  public void else_(final Consumer<Block> body) {
    this.elseBranch = Block.consume(body).statements();
    this.replace();
  }

  /** Returns an immutable snapshot of the resulting {@link IfStmt}. */
  public IfStmt freeze() {
    return new IfStmt(this.condition, this.thenBranch, this.elseIfs, this.elseBranch);
  }

  private void replace() {
    this.statements.set(this.index, this.freeze());
  }
}
