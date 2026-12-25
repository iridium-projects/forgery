package io.iridium4j.forgery.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable model of an annotation usage and its member values.
 *
 * @param type the annotation type
 * @param members the member values keyed by member name
 */
public record AnnotationUse(TypeRef type, Map<String, AnnotationValue> members) {

  /**
   * Creates an annotation use, validating the type and member names.
   */
  public AnnotationUse {
    Objects.requireNonNull(type, "type");
    members = Map.copyOf(Objects.requireNonNull(members, "members"));
    for (final String member : members.keySet()) {
      Names.requireIdentifier(member);
    }
  }

  /**
   * Creates an annotation use with no members for the given type.
   *
   * @param type the annotation type
   * @return a new annotation use
   */
  public static AnnotationUse of(final Class<?> type) {
    return new AnnotationUse(TypeRef.of(type), Map.of());
  }

  /**
   * Creates an annotation use with no members for the given type reference.
   *
   * @param type the annotation type reference
   * @return a new annotation use
   */
  public static AnnotationUse of(final TypeRef type) {
    return new AnnotationUse(type, Map.of());
  }

  /**
   * Returns a copy of this annotation use with the given member set.
   *
   * @param name the member name
   * @param value the member value
   * @return a new annotation use
   */
  public AnnotationUse member(final String name, final AnnotationValue value) {
    Objects.requireNonNull(value, "value");
    final Map<String, AnnotationValue> next = new LinkedHashMap<>(this.members);
    next.put(Names.requireIdentifier(name), value);
    return new AnnotationUse(this.type, next);
  }

  /**
   * Marker for the possible values of an annotation member.
   */
  public sealed interface AnnotationValue
      permits LiteralValue, ArrayValue, ClassValue, EnumValue, AnnotationNestedValue {
  }

  /**
   * A literal annotation value such as a string, number or boolean.
   *
   * @param value the literal value
   */
  public record LiteralValue(Object value) implements AnnotationValue {

    /**
     * Creates a literal value, requiring non-null content.
     */
    public LiteralValue {
      Objects.requireNonNull(value, "value");
    }
  }

  /**
   * An array-valued annotation member.
   *
   * @param values the element values
   */
  public record ArrayValue(List<AnnotationValue> values) implements AnnotationValue {

    /**
     * Creates an array value, copying the element list.
     */
    public ArrayValue {
      values = List.copyOf(Objects.requireNonNull(values, "values"));
    }
  }

  /**
   * A class literal annotation value.
   *
   * @param type the referenced class type
   */
  public record ClassValue(TypeRef type) implements AnnotationValue {

    /**
     * Creates a class value, requiring a non-null type.
     */
    public ClassValue {
      Objects.requireNonNull(type, "type");
    }
  }

  /**
   * An enum constant annotation value.
   *
   * @param type the enum type
   * @param name the constant name
   */
  public record EnumValue(TypeRef type, String name) implements AnnotationValue {

    /**
     * Creates an enum value, validating the type and constant name.
     */
    public EnumValue {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
    }
  }

  /**
   * A nested annotation value.
   *
   * @param annotation the nested annotation use
   */
  public record AnnotationNestedValue(AnnotationUse annotation) implements AnnotationValue {

    /**
     * Creates a nested annotation value, requiring a non-null annotation.
     */
    public AnnotationNestedValue {
      Objects.requireNonNull(annotation, "annotation");
    }
  }
}
