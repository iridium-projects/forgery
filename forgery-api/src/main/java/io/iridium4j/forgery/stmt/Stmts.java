package io.iridium4j.forgery.stmt;

import java.util.ArrayList;
import java.util.List;

/**
 * Utilities for producing deeply immutable statement trees.
 */
public final class Stmts {

  private Stmts() {
  }

  /**
   * Returns an immutable list in which every statement (and nested body) has
   * been frozen.
   *
   * @param statements the statements to freeze
   * @return an immutable, deeply frozen list
   */
  public static List<Stmt> freeze(final List<Stmt> statements) {
    final List<Stmt> frozen = new ArrayList<>(statements.size());
    for (final Stmt stmt : statements) {
      frozen.add(freeze(stmt));
    }
    return List.copyOf(frozen);
  }

  /**
   * Returns a deeply frozen copy of the given statement.
   *
   * <p>Compound statements are rebuilt with immutable child lists; leaf
   * statements are returned as-is.
   *
   * @param stmt the statement to freeze
   * @return the frozen statement
   */
  public static Stmt freeze(final Stmt stmt) {
    if (stmt instanceof IfStmt ifStmt) {
      return new IfStmt(
          ifStmt.condition(),
          freeze(ifStmt.thenBranch()),
          ifStmt.elseIfs().stream()
              .map(elseIf -> new IfStmt.ElseIf(elseIf.condition(), freeze(elseIf.body())))
              .toList(),
          freeze(ifStmt.elseBranch())
      );
    }
    if (stmt instanceof WhileStmt whileStmt) {
      return new WhileStmt(whileStmt.condition(), freeze(whileStmt.body()));
    }
    if (stmt instanceof DoWhileStmt doWhile) {
      return new DoWhileStmt(freeze(doWhile.body()), doWhile.condition());
    }
    if (stmt instanceof ForStmt forStmt) {
      return new ForStmt(freeze(forStmt.init()), forStmt.condition(), freeze(forStmt.update()), freeze(forStmt.body()));
    }
    if (stmt instanceof ForEachStmt forEach) {
      return new ForEachStmt(forEach.type(), forEach.name(), forEach.iterable(), freeze(forEach.body()));
    }
    if (stmt instanceof SwitchStmt switchStmt) {
      return new SwitchStmt(switchStmt.selector(), freezeCases(switchStmt.cases()));
    }
    if (stmt instanceof TryStmt tryStmt) {
      return new TryStmt(
          tryStmt.resources(),
          freeze(tryStmt.body()),
          tryStmt.catches().stream()
              .map(clause -> new TryStmt.CatchClause(clause.type(), clause.name(), freeze(clause.body())))
              .toList(),
          freeze(tryStmt.finallyBody())
      );
    }
    if (stmt instanceof SynchronizedStmt synchronizedStmt) {
      return new SynchronizedStmt(synchronizedStmt.monitor(), freeze(synchronizedStmt.body()));
    }
    if (stmt instanceof BlockStmt blockStmt) {
      return new BlockStmt(freeze(blockStmt.statements()));
    }
    return stmt;
  }

  private static List<SwitchCase> freezeCases(final List<SwitchCase> cases) {
    return cases.stream()
        .map(c -> new SwitchCase(
            c.labels(),
            c.patternType(),
            c.patternName(),
            c.guard(),
            freeze(c.body()),
            c.yieldValue(),
            c.defaultCase()
        ))
        .toList();
  }
}
