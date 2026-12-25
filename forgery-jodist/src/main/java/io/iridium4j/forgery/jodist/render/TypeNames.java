package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.model.AnnotatedRef;
import io.iridium4j.forgery.model.ArrayRef;
import io.iridium4j.forgery.model.ClassRef;
import io.iridium4j.forgery.model.ParameterizedRef;
import io.iridium4j.forgery.model.PrimitiveRef;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVarRef;
import io.iridium4j.forgery.model.WildcardRef;
import com.io7m.jodist.AnnotationSpec;
import com.io7m.jodist.ArrayTypeName;
import com.io7m.jodist.ClassName;
import com.io7m.jodist.ParameterizedTypeName;
import com.io7m.jodist.TypeName;
import com.io7m.jodist.TypeVariableName;
import com.io7m.jodist.WildcardTypeName;
import java.util.List;

/**
 * Converts model type references into Jodist type names.
 */
public final class TypeNames {

  private TypeNames() {
  }

  /**
   * Converts a type reference to a Jodist type name.
   *
   * @param type the type reference
   * @return the corresponding Jodist type name
   */
  public static TypeName of(final TypeRef type) {
    return switch (type) {
      case PrimitiveRef primitive -> primitive(primitive);
      case ClassRef classRef -> className(classRef);
      case ArrayRef array -> array(array);
      case ParameterizedRef parameterized -> parameterized(parameterized);
      case TypeVarRef typeVar -> typeVar(typeVar);
      case WildcardRef wildcard -> wildcard(wildcard);
      case AnnotatedRef annotated -> of(annotated.type()).annotated(
          annotated.annotations().stream().map(AnnotationSpecs::of).toArray(AnnotationSpec[]::new)
      );
    };
  }

  /**
   * Converts a class reference to a Jodist class name.
   *
   * @param ref the class reference
   * @return the corresponding Jodist class name
   */
  public static ClassName className(final ClassRef ref) {
    final List<String> names = ref.simpleNames();
    if (names.size() == 1) {
      return ClassName.get(ref.packageName(), names.getFirst());
    }
    return ClassName.get(ref.packageName(), names.getFirst(), names.subList(1, names.size()).toArray(String[]::new));
  }

  private static TypeName primitive(final PrimitiveRef primitive) {
    return switch (primitive.name()) {
      case "void" -> TypeName.VOID;
      case "boolean" -> TypeName.BOOLEAN;
      case "byte" -> TypeName.BYTE;
      case "short" -> TypeName.SHORT;
      case "int" -> TypeName.INT;
      case "long" -> TypeName.LONG;
      case "char" -> TypeName.CHAR;
      case "float" -> TypeName.FLOAT;
      case "double" -> TypeName.DOUBLE;
      default -> throw new IllegalStateException("unknown primitive: " + primitive.name());
    };
  }

  private static TypeName array(final ArrayRef array) {
    TypeName current = of(array.component());
    for (int i = 0; i < array.dimensions(); i++) {
      current = ArrayTypeName.of(current);
    }
    return current;
  }

  private static TypeName parameterized(final ParameterizedRef parameterized) {
    final TypeName raw = of(parameterized.raw());
    if (!(raw instanceof ClassName className)) {
      throw new IllegalStateException("parameterized raw type must be a class: " + parameterized.raw());
    }
    final TypeName[] args = parameterized.arguments().stream().map(TypeNames::of).toArray(TypeName[]::new);
    return ParameterizedTypeName.get(className, args);
  }

  private static TypeName typeVar(final TypeVarRef typeVar) {
    if (typeVar.bounds().isEmpty()) {
      return TypeVariableName.get(typeVar.name());
    }
    return TypeVariableName.get(typeVar.name(), typeVar.bounds().stream().map(TypeNames::of).toArray(TypeName[]::new));
  }

  private static TypeName wildcard(final WildcardRef wildcard) {
    if (!wildcard.superBounds().isEmpty()) {
      return WildcardTypeName.supertypeOf(of(wildcard.superBounds().getFirst()));
    }
    if (!wildcard.extendsBounds().isEmpty()) {
      return WildcardTypeName.subtypeOf(of(wildcard.extendsBounds().getFirst()));
    }
    return WildcardTypeName.subtypeOf(Object.class);
  }
}
