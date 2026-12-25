package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * An enhanced {@code for} loop over an iterable.
 *
 * @param type the element type
 * @param name the loop variable name
 * @param iterable the iterated expression
 * @param body the immutable loop body
 */
public record ForEachStmt(TypeRef type, String name, Expr iterable, List<Stmt> body) implements Stmt {

  /** Canonical constructor; validates components and copies the body. */
  public ForEachStmt {
    Objects.requireNonNull(type, "type");
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(iterable, "iterable");
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
