package cc.asylum.forgery.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record AnnotationUse(TypeRef type, Map<String, AnnotationValue> members) {

  public AnnotationUse {
    Objects.requireNonNull(type, "type");
    members = Map.copyOf(Objects.requireNonNull(members, "members"));
    for (final String member : members.keySet()) {
      Names.requireIdentifier(member);
    }
  }

  public static AnnotationUse of(final Class<?> type) {
    return new AnnotationUse(TypeRef.of(type), Map.of());
  }

  public static AnnotationUse of(final TypeRef type) {
    return new AnnotationUse(type, Map.of());
  }

  public AnnotationUse member(final String name, final AnnotationValue value) {
    Objects.requireNonNull(value, "value");
    final Map<String, AnnotationValue> next = new LinkedHashMap<>(this.members);
    next.put(Names.requireIdentifier(name), value);
    return new AnnotationUse(this.type, next);
  }

  public sealed interface AnnotationValue
      permits LiteralValue, ArrayValue, ClassValue, EnumValue, AnnotationNestedValue {
  }

  public record LiteralValue(Object value) implements AnnotationValue {

    public LiteralValue {
      Objects.requireNonNull(value, "value");
    }
  }

  public record ArrayValue(List<AnnotationValue> values) implements AnnotationValue {

    public ArrayValue {
      values = List.copyOf(Objects.requireNonNull(values, "values"));
    }
  }

  public record ClassValue(TypeRef type) implements AnnotationValue {

    public ClassValue {
      Objects.requireNonNull(type, "type");
    }
  }

  public record EnumValue(TypeRef type, String name) implements AnnotationValue {

    public EnumValue {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
    }
  }

  public record AnnotationNestedValue(AnnotationUse annotation) implements AnnotationValue {

    public AnnotationNestedValue {
      Objects.requireNonNull(annotation, "annotation");
    }
  }
}
