package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;

/**
 * A lambda expression with either an expression body or a block body.
 *
 * <p>Exactly one body form is expected: {@code expressionBody} for a concise
 * expression, or a non-empty {@code blockBody} for a statement block.
 *
 * @param parameters the immutable parameter names
 * @param expressionBody the expression body, or {@code null}
 * @param blockBody the immutable block body, empty when using an expression
 */
public record LambdaExpr(List<String> parameters, Expr expressionBody, List<Stmt> blockBody) implements Expr {

  /** Canonical constructor; validates parameters and copies the block body. */
  public LambdaExpr {
    parameters = List.copyOf(Objects.requireNonNull(parameters, "parameters"));
    for (final String parameter : parameters) {
      Names.requireIdentifier(parameter);
    }
    blockBody = List.copyOf(Objects.requireNonNull(blockBody, "blockBody"));
  }
}
