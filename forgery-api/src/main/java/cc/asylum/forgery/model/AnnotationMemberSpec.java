package cc.asylum.forgery.model;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

public record AnnotationMemberSpec(
    String name,
    TypeRef type,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc,
    Optional<Expr> defaultValue
) {

  public AnnotationMemberSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
    Objects.requireNonNull(defaultValue, "defaultValue");
  }
}
