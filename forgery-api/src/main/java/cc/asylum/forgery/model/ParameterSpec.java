package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.lang.model.element.Modifier;

public record ParameterSpec(
    String name,
    TypeRef type,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    boolean varargs
) {

  public ParameterSpec {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
  }
}
