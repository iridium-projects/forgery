package io.iridium4j.forgery.model;

import java.util.List;
import java.util.Objects;

/**
 * A type reference annotated with one or more annotation uses.
 *
 * @param type the underlying type reference
 * @param annotations the annotations applied to the type
 */
public record AnnotatedRef(TypeRef type, List<AnnotationUse> annotations) implements TypeRef {

  /**
   * Creates an annotated reference, validating the type and copying the
   * annotation list.
   */
  public AnnotatedRef {
    Objects.requireNonNull(type, "type");
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
  }
}
