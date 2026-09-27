package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;

public record AnnotatedRef(TypeRef type, List<AnnotationUse> annotations) implements TypeRef {

  public AnnotatedRef {
    Objects.requireNonNull(type, "type");
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
  }
}
