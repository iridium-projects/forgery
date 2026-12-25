package io.iridium4j.forgery.type;

import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.TypeRef;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder for an {@link AnnotationUse} and its member values.
 *
 * <p>Members are kept in insertion order and plain Java values are converted
 * to their model representation by {@link #member(String, Object)}.
 */
public final class AnnotationUseBuilder {

  private final TypeRef type;
  private final Map<String, AnnotationUse.AnnotationValue> members = new LinkedHashMap<>();

  /**
   * Creates a builder for an annotation use of the given type.
   *
   * @param type the annotation type reference
   */
  public AnnotationUseBuilder(final TypeRef type) {
    this.type = type;
  }

  /**
   * Sets a member value, converting plain Java values into model values.
   *
   * @param name the member name
   * @param value the member value
   * @return this builder for chaining
   */
  public AnnotationUseBuilder member(final String name, final Object value) {
    this.members.put(name, toValue(value));
    return this;
  }

  /**
   * Builds the annotation use from the current members.
   *
   * @return an immutable annotation use
   */
  public AnnotationUse build() {
    return new AnnotationUse(this.type, this.members);
  }

  private static AnnotationUse.AnnotationValue toValue(final Object value) {
    if (value instanceof AnnotationUse.AnnotationValue annotationValue) {
      return annotationValue;
    }
    if (value instanceof AnnotationUse nested) {
      return new AnnotationUse.AnnotationNestedValue(nested);
    }
    if (value instanceof TypeRef typeRef) {
      return new AnnotationUse.ClassValue(typeRef);
    }
    if (value instanceof Class<?> cls) {
      return new AnnotationUse.ClassValue(TypeRef.of(cls));
    }
    if (value instanceof Enum<?> enumValue) {
      return new AnnotationUse.EnumValue(TypeRef.of(enumValue.getDeclaringClass()), enumValue.name());
    }
    if (value instanceof List<?> list) {
      return new AnnotationUse.ArrayValue(list.stream().map(AnnotationUseBuilder::toValue).toList());
    }
    if (value != null && value.getClass().isArray()) {
      final int length = java.lang.reflect.Array.getLength(value);
      final java.util.ArrayList<AnnotationUse.AnnotationValue> values = new java.util.ArrayList<>(length);
      for (int i = 0; i < length; i++) {
        values.add(toValue(java.lang.reflect.Array.get(value, i)));
      }
      return new AnnotationUse.ArrayValue(values);
    }
    return new AnnotationUse.LiteralValue(value);
  }
}
