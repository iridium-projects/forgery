package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

/**
 * An instance creation expression, {@code new Type(arguments...)}.
 *
 * @param type the instantiated type
 * @param arguments the immutable constructor argument list
 */
public record NewExpr(TypeRef type, List<Expr> arguments) implements Expr {

  /** Canonical constructor; validates the type and copies the arguments. */
  public NewExpr {
    Objects.requireNonNull(type, "type");
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
