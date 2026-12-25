package io.iridium4j.forgery.model;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable model of an enum constant.
 *
 * @param name the constant name
 * @param arguments the constructor arguments
 * @param anonymousBody the optional anonymous class body
 * @param javadoc the optional Javadoc
 */
public record EnumConstantSpec(
    String name,
    List<Expr> arguments,
    Optional<TypeDecl> anonymousBody,
    Optional<Javadoc> javadoc
) {

  /**
   * Creates an enum constant, validating the name and copying collections.
   */
  public EnumConstantSpec {
    name = Names.requireIdentifier(name);
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
    Objects.requireNonNull(anonymousBody, "anonymousBody");
    Objects.requireNonNull(javadoc, "javadoc");
  }
}
