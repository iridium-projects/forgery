package io.iridium4j.forgery.model;

import java.util.Objects;

/**
 * Immutable reference to a Java type.
 *
 * <p>Implementations cover primitives, declared classes, arrays, parameterized
 * types, type variables, wildcards and annotated types. Convenience factories
 * are provided for common Java types and for building composite references.
 */
public sealed interface TypeRef
    permits PrimitiveRef, ClassRef, ArrayRef, ParameterizedRef, TypeVarRef, WildcardRef, AnnotatedRef {

  /** A reference to {@code void}. */
  TypeRef VOID = PrimitiveRef.VOID;
  /** A reference to {@code boolean}. */
  TypeRef BOOLEAN = PrimitiveRef.BOOLEAN;
  /** A reference to {@code byte}. */
  TypeRef BYTE = PrimitiveRef.BYTE;
  /** A reference to {@code short}. */
  TypeRef SHORT = PrimitiveRef.SHORT;
  /** A reference to {@code int}. */
  TypeRef INT = PrimitiveRef.INT;
  /** A reference to {@code long}. */
  TypeRef LONG = PrimitiveRef.LONG;
  /** A reference to {@code char}. */
  TypeRef CHAR = PrimitiveRef.CHAR;
  /** A reference to {@code float}. */
  TypeRef FLOAT = PrimitiveRef.FLOAT;
  /** A reference to {@code double}. */
  TypeRef DOUBLE = PrimitiveRef.DOUBLE;
  /** A reference to {@link Object}. */
  TypeRef OBJECT = ClassRef.OBJECT;
  /** A reference to {@link String}. */
  TypeRef STRING = ClassRef.STRING;

  /**
   * Creates a type reference from a reflective class, handling primitives and
   * arrays.
   *
   * @param type the class to reference
   * @return a type reference for the given class
   */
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

  /**
   * Creates a type reference from a type name.
   *
   * @param name the primitive or class name
   * @return a type reference for the given name
   */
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

  /**
   * Creates a parameterized type reference.
   *
   * @param raw the raw type
   * @param arguments the type arguments
   * @return the parameterized reference
   */
  static TypeRef parameterized(final TypeRef raw, final TypeRef... arguments) {
    return new ParameterizedRef(raw, java.util.List.of(arguments));
  }

  /**
   * Creates a parameterized type reference.
   *
   * @param raw the raw class
   * @param arguments the type arguments
   * @return the parameterized reference
   */
  static TypeRef parameterized(final Class<?> raw, final TypeRef... arguments) {
    return parameterized(of(raw), arguments);
  }

  /**
   * Creates an unbounded type variable reference.
   *
   * @param name the type variable name
   * @return the type variable reference
   */
  static TypeRef typeVar(final String name) {
    return new TypeVarRef(name, java.util.List.of());
  }

  /**
   * Creates an unbounded wildcard reference.
   *
   * @return the wildcard reference
   */
  static TypeRef wildcard() {
    return WildcardRef.unbounded();
  }

  /**
   * Creates a wildcard with an upper bound.
   *
   * @param bound the upper bound
   * @return the wildcard reference
   */
  static TypeRef wildcardExtends(final TypeRef bound) {
    return WildcardRef.extends_(bound);
  }

  /**
   * Creates a wildcard with a lower bound.
   *
   * @param bound the lower bound
   * @return the wildcard reference
   */
  static TypeRef wildcardSuper(final TypeRef bound) {
    return WildcardRef.super_(bound);
  }

  /**
   * Returns a single-dimension array reference of this type.
   *
   * @return the array reference
   */
  default TypeRef array() {
    return this.array(1);
  }

  /**
   * Returns an array reference with the given number of dimensions, flattening
   * any existing array levels.
   *
   * @param dimensions the number of dimensions, at least one
   * @return the array reference
   * @throws IllegalArgumentException if {@code dimensions} is less than one
   */
  default TypeRef array(final int dimensions) {
    if (dimensions < 1) {
      throw new IllegalArgumentException("dimensions must be >= 1");
    }
    if (this instanceof ArrayRef array) {
      return new ArrayRef(array.component(), array.dimensions() + dimensions);
    }
    return new ArrayRef(this, dimensions);
  }

  /**
   * Returns this type annotated with the given annotations.
   *
   * @param annotations the annotations to apply
   * @return the annotated type reference
   */
  default TypeRef annotated(final AnnotationUse... annotations) {
    return new AnnotatedRef(this, java.util.List.of(annotations));
  }

  /**
   * Tests whether this reference is a primitive type.
   *
   * @return {@code true} if this is a primitive reference
   */
  default boolean isPrimitive() {
    return this instanceof PrimitiveRef;
  }

  /**
   * Tests whether this reference denotes {@code void}.
   *
   * @return {@code true} if this is the {@code void} type
   */
  default boolean isVoid() {
    return this == VOID || (this instanceof PrimitiveRef primitive && primitive.name().equals("void"));
  }
}
