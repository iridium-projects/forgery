package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

/**
 * An {@code if} statement with optional {@code else if} and {@code else}
 * branches.
 *
 * @param condition the branch condition
 * @param thenBranch the immutable {@code then} body
 * @param elseIfs the immutable {@code else if} clauses
 * @param elseBranch the immutable {@code else} body, empty when absent
 */
public record IfStmt(Expr condition, List<Stmt> thenBranch, List<ElseIf> elseIfs, List<Stmt> elseBranch)
    implements Stmt {

  /** Canonical constructor; validates the condition and copies branches. */
  public IfStmt {
    Objects.requireNonNull(condition, "condition");
    thenBranch = List.copyOf(Objects.requireNonNull(thenBranch, "thenBranch"));
    elseIfs = List.copyOf(Objects.requireNonNull(elseIfs, "elseIfs"));
    elseBranch = elseBranch == null ? List.of() : List.copyOf(elseBranch);
  }

  /**
   * A single {@code else if} clause.
   *
   * @param condition the clause condition
   * @param body the immutable clause body
   */
  public record ElseIf(Expr condition, List<Stmt> body) {

    /** Canonical constructor; validates the condition and copies the body. */
    public ElseIf {
      Objects.requireNonNull(condition, "condition");
      body = List.copyOf(Objects.requireNonNull(body, "body"));
    }
  }
}
