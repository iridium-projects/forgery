package io.iridium4j.forgery.stmt;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * A {@code try} statement with optional resources, catch clauses and a
 * {@code finally} block.
 *
 * @param resources the immutable declared resources
 * @param body the immutable try body
 * @param catches the immutable catch clauses
 * @param finallyBody the immutable {@code finally} body, empty when absent
 */
public record TryStmt(
    List<Resource> resources,
    List<Stmt> body,
    List<CatchClause> catches,
    List<Stmt> finallyBody
) implements Stmt {

  /** Canonical constructor; copies the mutable lists to immutable ones. */
  public TryStmt {
    resources = List.copyOf(Objects.requireNonNull(resources, "resources"));
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    catches = List.copyOf(Objects.requireNonNull(catches, "catches"));
    finallyBody = finallyBody == null ? List.of() : List.copyOf(finallyBody);
  }

  /**
   * A declared try-with-resources variable.
   *
   * @param type the resource type
   * @param name the resource name
   * @param initializer the resource initializer
   */
  public record Resource(TypeRef type, String name, Expr initializer) {

    /** Canonical constructor; validates all components. */
    public Resource {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
      Objects.requireNonNull(initializer, "initializer");
    }
  }

  /**
   * A single {@code catch} clause.
   *
   * @param type the caught exception type
   * @param name the exception variable name
   * @param body the immutable clause body
   */
  public record CatchClause(TypeRef type, String name, List<Stmt> body) {

    /** Canonical constructor; validates components and copies the body. */
    public CatchClause {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
      body = List.copyOf(Objects.requireNonNull(body, "body"));
    }
  }
}
