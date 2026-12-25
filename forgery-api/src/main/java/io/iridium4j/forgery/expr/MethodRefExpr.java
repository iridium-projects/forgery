package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;

/**
 * A method reference, either bound to a receiver or to a type.
 *
 * <p>Exactly one of {@code receiver} or {@code owner} is non-{@code null},
 * producing {@code receiver::name} or {@code Owner::name} respectively.
 *
 * @param receiver the bound receiver, or {@code null}
 * @param owner the referenced type, or {@code null}
 * @param name the referenced method name
 */
public record MethodRefExpr(Expr receiver, TypeRef owner, String name) implements Expr {

  /** Canonical constructor; enforces exactly one reference target. */
  public MethodRefExpr {
    if ((receiver == null) == (owner == null)) {
      throw new IllegalArgumentException("method ref requires exactly one of receiver or owner");
    }
    name = Names.requireMethodRefName(name);
  }
}
