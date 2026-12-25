package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Immutable model of a method or constructor parameter.
 *
 * @param name the parameter name
 * @param type the parameter type
 * @param modifiers the parameter modifiers
 * @param annotations the annotations on the parameter
 * @param varargs whether the parameter is variadic
 */
public record ParameterSpec(
    String name,
    TypeRef type,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    boolean varargs
) {

  /**
   * Creates a parameter declaration, validating the name and copying
   * collections.
   */
  public ParameterSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
  }
}
