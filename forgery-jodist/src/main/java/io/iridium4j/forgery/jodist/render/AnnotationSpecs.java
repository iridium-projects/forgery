package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.ClassRef;
import io.iridium4j.forgery.model.TypeRef;
import com.io7m.jodist.AnnotationSpec;
import com.io7m.jodist.ClassName;
import com.io7m.jodist.CodeBlock;
import java.util.Map;

/**
 * Converts model annotation uses into Jodist annotation specs.
 */
public final class AnnotationSpecs {

  private AnnotationSpecs() {
  }

  /**
   * Creates a Jodist annotation spec from a model annotation use.
   *
   * @param use the annotation use to convert
   * @return the equivalent Jodist annotation spec
   */
  public static AnnotationSpec of(final AnnotationUse use) {
    final AnnotationSpec.Builder builder = AnnotationSpec.builder(className(use.type()));

    for (final Map.Entry<String, AnnotationUse.AnnotationValue> entry : use.members().entrySet()) {
      builder.addMember(entry.getKey(), member(entry.getValue()));
    }

    return builder.build();
  }

  private static ClassName className(final TypeRef type) {
    if (type instanceof final ClassRef classRef) {
      return TypeNames.className(classRef);
    }

    throw new IllegalStateException("annotation type must be a class: " + type);
  }

  private static CodeBlock member(final AnnotationUse.AnnotationValue value) {
    return switch (value) {
      case AnnotationUse.LiteralValue literal -> literal(literal.value());
      case AnnotationUse.ClassValue classValue -> CodeBlock.of("$T.class", TypeNames.of(classValue.type()));
      case AnnotationUse.EnumValue enumValue -> CodeBlock.of("$T.$L", TypeNames.of(enumValue.type()), enumValue.name());
      case AnnotationUse.AnnotationNestedValue nested -> CodeBlock.of("$L", of(nested.annotation()));
      case AnnotationUse.ArrayValue array -> {
        final CodeBlock.Builder builder = CodeBlock.builder().add("{");
        for (int i = 0; i < array.values().size(); i++) {
          if (i > 0) {
            builder.add(", ");
          }

          builder.add(member(array.values().get(i)));
        }

        yield builder.add("}").build();
      }
    };
  }

  private static CodeBlock literal(final Object value) {
    return Literals.of(value);
  }
}
