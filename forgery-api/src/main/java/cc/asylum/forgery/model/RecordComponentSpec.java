package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record RecordComponentSpec(
    String name,
    TypeRef type,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc
) {

  public RecordComponentSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
  }
}
