package io.iridium4j.forgery.model;

import java.util.Objects;

/**
 * A primitive type reference such as {@code int} or {@code void}.
 *
 * @param name the primitive name
 */
public record PrimitiveRef(String name) implements TypeRef {

  /** The {@code void} primitive. */
  public static final PrimitiveRef VOID = new PrimitiveRef("void");
  /** The {@code boolean} primitive. */
  public static final PrimitiveRef BOOLEAN = new PrimitiveRef("boolean");
  /** The {@code byte} primitive. */
  public static final PrimitiveRef BYTE = new PrimitiveRef("byte");
  /** The {@code short} primitive. */
  public static final PrimitiveRef SHORT = new PrimitiveRef("short");
  /** The {@code int} primitive. */
  public static final PrimitiveRef INT = new PrimitiveRef("int");
  /** The {@code long} primitive. */
  public static final PrimitiveRef LONG = new PrimitiveRef("long");
  /** The {@code char} primitive. */
  public static final PrimitiveRef CHAR = new PrimitiveRef("char");
  /** The {@code float} primitive. */
  public static final PrimitiveRef FLOAT = new PrimitiveRef("float");
  /** The {@code double} primitive. */
  public static final PrimitiveRef DOUBLE = new PrimitiveRef("double");

  /**
   * Creates a primitive reference, validating the primitive name.
   *
   * @throws IllegalArgumentException if the name is not a Java primitive
   */
  public PrimitiveRef {
    Objects.requireNonNull(name, "name");
    if (!name.equals("void") && !name.equals("boolean") && !name.equals("byte") && !name.equals("short")
        && !name.equals("int") && !name.equals("long") && !name.equals("char") && !name.equals("float")
        && !name.equals("double")) {
      throw new IllegalArgumentException("unknown primitive: " + name);
    }
  }

  /**
   * Returns the primitive type reference matching the given primitive class.
   *
   * @param type the primitive {@link Class} literal
   * @return the corresponding {@link PrimitiveRef}
   * @throws IllegalArgumentException if {@code type} is not a Java primitive class
   */
  static PrimitiveRef of(final Class<?> type) {
    if (type == void.class) {
      return VOID;
    }

    if (type == boolean.class) {
      return BOOLEAN;
    }

    if (type == byte.class) {
      return BYTE;
    }

    if (type == short.class) {
      return SHORT;
    }

    if (type == int.class) {
      return INT;
    }

    if (type == long.class) {
      return LONG;
    }

    if (type == char.class) {
      return CHAR;
    }

    if (type == float.class) {
      return FLOAT;
    }

    if (type == double.class) {
      return DOUBLE;
    }

    throw new IllegalArgumentException("not a primitive: " + type);
  }

  /**
   * Returns the boxed counterpart of this primitive type.
   *
   * @return a class reference to the wrapper type
   */
  public TypeRef boxed() {
    return switch (this.name) {
      case "void" -> TypeRef.of(Void.class);
      case "boolean" -> TypeRef.of(Boolean.class);
      case "byte" -> TypeRef.of(Byte.class);
      case "short" -> TypeRef.of(Short.class);
      case "int" -> TypeRef.of(Integer.class);
      case "long" -> TypeRef.of(Long.class);
      case "char" -> TypeRef.of(Character.class);
      case "float" -> TypeRef.of(Float.class);
      case "double" -> TypeRef.of(Double.class);
      default -> throw new IllegalStateException("unknown primitive: " + this.name);
    };
  }
}
