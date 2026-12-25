package io.iridium4j.forgery.model;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Immutable model of an annotation type member.
 *
 * @param name the member name
 * @param type the member type
 * @param modifiers the member modifiers
 * @param annotations the annotations on the member
 * @param javadoc the optional Javadoc
 * @param defaultValue the optional default value expression
 */
public record AnnotationMemberSpec(
    String name,
    TypeRef type,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc,
    Optional<Expr> defaultValue
) {

  /**
   * Creates an annotation member, validating the name and copying collections.
   */
  public AnnotationMemberSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
    Objects.requireNonNull(defaultValue, "defaultValue");
  }
}
