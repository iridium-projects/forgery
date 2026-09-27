package cc.asylum.forgery.model;

import java.util.Objects;

public sealed interface TypeRef
    permits PrimitiveRef, ClassRef, ArrayRef, ParameterizedRef, TypeVarRef, WildcardRef, AnnotatedRef {

  TypeRef VOID = PrimitiveRef.VOID;
  TypeRef BOOLEAN = PrimitiveRef.BOOLEAN;
  TypeRef BYTE = PrimitiveRef.BYTE;
  TypeRef SHORT = PrimitiveRef.SHORT;
  TypeRef INT = PrimitiveRef.INT;
  TypeRef LONG = PrimitiveRef.LONG;
  TypeRef CHAR = PrimitiveRef.CHAR;
  TypeRef FLOAT = PrimitiveRef.FLOAT;
  TypeRef DOUBLE = PrimitiveRef.DOUBLE;
  TypeRef OBJECT = ClassRef.OBJECT;
  TypeRef STRING = ClassRef.STRING;

  static TypeRef of(final Class<?> type) {
    Objects.requireNonNull(type, "type");
    if (type.isPrimitive()) {
      return PrimitiveRef.of(type);
    }
    if (type.isArray()) {
      int dims = 0;
      Class<?> component = type;
      while (component.isArray()) {
        dims++;
        component = component.getComponentType();
      }
      return new ArrayRef(of(component), dims);
    }
    return ClassRef.of(type);
  }

  static TypeRef of(final String name) {
    Objects.requireNonNull(name, "name");
    return switch (name) {
      case "void" -> VOID;
      case "boolean" -> BOOLEAN;
      case "byte" -> BYTE;
      case "short" -> SHORT;
      case "int" -> INT;
      case "long" -> LONG;
      case "char" -> CHAR;
      case "float" -> FLOAT;
      case "double" -> DOUBLE;
      default -> ClassRef.of(name);
    };
  }

  static TypeRef parameterized(final TypeRef raw, final TypeRef... arguments) {
    return new ParameterizedRef(raw, java.util.List.of(arguments));
  }

  static TypeRef parameterized(final Class<?> raw, final TypeRef... arguments) {
    return parameterized(of(raw), arguments);
  }

  static TypeRef typeVar(final String name) {
    return new TypeVarRef(name, java.util.List.of());
  }

  static TypeRef wildcard() {
    return WildcardRef.unbounded();
  }

  static TypeRef wildcardExtends(final TypeRef bound) {
    return WildcardRef.extends_(bound);
  }

  static TypeRef wildcardSuper(final TypeRef bound) {
    return WildcardRef.super_(bound);
  }

  default TypeRef array() {
    return this.array(1);
  }

  default TypeRef array(final int dimensions) {
    if (dimensions < 1) {
      throw new IllegalArgumentException("dimensions must be >= 1");
    }
    if (this instanceof ArrayRef array) {
      return new ArrayRef(array.component(), array.dimensions() + dimensions);
    }
    return new ArrayRef(this, dimensions);
  }

  default TypeRef annotated(final AnnotationUse... annotations) {
    return new AnnotatedRef(this, java.util.List.of(annotations));
  }

  default boolean isPrimitive() {
    return this instanceof PrimitiveRef;
  }

  default boolean isVoid() {
    return this == VOID || (this instanceof PrimitiveRef primitive && primitive.name().equals("void"));
  }
}
