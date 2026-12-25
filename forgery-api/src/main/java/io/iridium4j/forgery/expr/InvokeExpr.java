package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import java.util.List;
import java.util.Objects;

/**
 * An instance method invocation, {@code receiver.name(arguments...)}.
 *
 * @param receiver the invocation target
 * @param name the method name
 * @param arguments the immutable argument list
 */
public record InvokeExpr(Expr receiver, String name, List<Expr> arguments) implements Expr {

  /** Canonical constructor; validates the receiver, name and arguments. */
  public InvokeExpr {
    Objects.requireNonNull(receiver, "receiver");
    name = Names.requireIdentifier(name);

    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
