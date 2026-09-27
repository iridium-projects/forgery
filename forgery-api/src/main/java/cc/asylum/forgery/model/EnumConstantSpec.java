package cc.asylum.forgery.model;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record EnumConstantSpec(
    String name,
    List<Expr> arguments,
    Optional<TypeDecl> anonymousBody,
    Optional<Javadoc> javadoc
) {

  public EnumConstantSpec {
    name = Names.requireIdentifier(name);
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
    Objects.requireNonNull(anonymousBody, "anonymousBody");
    Objects.requireNonNull(javadoc, "javadoc");
  }
}
