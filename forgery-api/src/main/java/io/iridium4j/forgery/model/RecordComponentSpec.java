package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable model of a record component.
 *
 * @param name the component name
 * @param type the component type
 * @param annotations the annotations on the component
 * @param javadoc the optional Javadoc
 */
public record RecordComponentSpec(
    String name,
    TypeRef type,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc
) {

  /**
   * Creates a record component, validating the name and copying collections.
   */
  public RecordComponentSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
  }
}
