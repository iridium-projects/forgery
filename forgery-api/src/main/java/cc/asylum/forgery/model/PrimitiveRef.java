package cc.asylum.forgery.model;

import java.util.Objects;

public record PrimitiveRef(String name) implements TypeRef {

  public static final PrimitiveRef VOID = new PrimitiveRef("void");
  public static final PrimitiveRef BOOLEAN = new PrimitiveRef("boolean");
  public static final PrimitiveRef BYTE = new PrimitiveRef("byte");
  public static final PrimitiveRef SHORT = new PrimitiveRef("short");
  public static final PrimitiveRef INT = new PrimitiveRef("int");
  public static final PrimitiveRef LONG = new PrimitiveRef("long");
  public static final PrimitiveRef CHAR = new PrimitiveRef("char");
  public static final PrimitiveRef FLOAT = new PrimitiveRef("float");
  public static final PrimitiveRef DOUBLE = new PrimitiveRef("double");

  public PrimitiveRef {
    Objects.requireNonNull(name, "name");
    if (!name.equals("void") && !name.equals("boolean") && !name.equals("byte") && !name.equals("short")
        && !name.equals("int") && !name.equals("long") && !name.equals("char") && !name.equals("float")
        && !name.equals("double")) {
      throw new IllegalArgumentException("unknown primitive: " + name);
    }
  }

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
