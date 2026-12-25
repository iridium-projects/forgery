package io.iridium4j.forgery.model;

import io.iridium4j.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Immutable model of a field declaration.
 *
 * @param name the field name
 * @param type the field type
 * @param modifiers the field modifiers
 * @param annotations the annotations on the field
 * @param javadoc the optional Javadoc
 * @param initializer the optional initializer expression
 */
public record FieldSpec(
    String name,
    TypeRef type,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc,
    Optional<Expr> initializer
) {

  /**
   * Creates a field declaration, validating the name and copying collections.
   */
  public FieldSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
    Objects.requireNonNull(initializer, "initializer");
  }
}
