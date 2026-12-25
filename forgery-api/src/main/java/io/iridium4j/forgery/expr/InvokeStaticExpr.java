package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * A static method invocation, {@code Owner.name(arguments...)}.
 *
 * @param owner the declaring type
 * @param name the method name
 * @param arguments the immutable argument list
 */
public record InvokeStaticExpr(TypeRef owner, String name, List<Expr> arguments) implements Expr {

  /** Canonical constructor; validates the owner, name and arguments. */
  public InvokeStaticExpr {
    Objects.requireNonNull(owner, "owner");
    name = Names.requireIdentifier(name);
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
