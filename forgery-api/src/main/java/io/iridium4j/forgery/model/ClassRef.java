package io.iridium4j.forgery.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A reference to a declared class, represented by its package and the chain of
 * simple names from the top-level type down to the nested type.
 *
 * @param packageName the package name, possibly empty for the default package
 * @param simpleNames the simple names of the enclosing and nested types
 */
public record ClassRef(String packageName, List<String> simpleNames) implements TypeRef {

  /** A reference to {@link Object}. */
  public static final ClassRef OBJECT = ClassRef.of(Object.class);
  /** A reference to {@link String}. */
  public static final ClassRef STRING = ClassRef.of(String.class);

  /**
   * Creates a class reference, validating the package and simple names.
   */
  public ClassRef {
    packageName = Names.requirePackage(packageName);
    simpleNames = List.copyOf(Objects.requireNonNull(simpleNames, "simpleNames"));
    if (simpleNames.isEmpty()) {
      throw new IllegalArgumentException("simpleNames must not be empty");
    }
    for (final String simpleName : simpleNames) {
      Names.requireTypeIdentifier(simpleName);
    }
  }

  /**
   * Creates a class reference from a reflective class.
   *
   * @param type the class to reference
   * @return a class reference for the given type
   * @throws IllegalArgumentException if the type is primitive or an array
   */
  public static ClassRef of(final Class<?> type) {
    Objects.requireNonNull(type, "type");
    if (type.isPrimitive() || type.isArray()) {
      throw new IllegalArgumentException("not a declared class: " + type);
    }
    final List<String> names = new ArrayList<>();
    Class<?> current = type;
    while (current != null) {
      names.addFirst(current.getSimpleName());
      final Class<?> enclosing = current.getEnclosingClass();
      if (enclosing == null) {
        return new ClassRef(current.getPackageName(), names);
      }
      current = enclosing;
    }
    throw new IllegalStateException("unreachable");
  }

  /**
   * Parses a fully qualified class name into a reference.
   *
   * @param name the fully qualified class name
   * @return the parsed class reference
   */
  public static ClassRef of(final String name) {
    Objects.requireNonNull(name, "name");
    if (name.isEmpty()) {
      throw new IllegalArgumentException("class name must not be empty");
    }

    final String[] parts = name.split("\\.", -1);
    int firstSimple = 0;
    while (firstSimple < parts.length && isPackagePart(parts[firstSimple])) {
      firstSimple++;
    }

    if (firstSimple == parts.length) {
      firstSimple = parts.length - 1;
    }

    final String packageName = firstSimple == 0 ? "" : String.join(".", List.of(parts).subList(0, firstSimple));
    return new ClassRef(packageName, List.of(parts).subList(firstSimple, parts.length));
  }

  /**
   * Returns the simple name of the referenced type.
   *
   * @return the innermost simple name
   */
  public String simpleName() {
    return this.simpleNames.getLast();
  }

  /**
   * Returns the canonical name, including the package when present.
   *
   * @return the canonical class name
   */
  public String canonicalName() {
    final String joined = String.join(".", this.simpleNames);
    if (this.packageName.isEmpty()) {
      return joined;
    }
    return this.packageName + "." + joined;
  }

  /**
   * Returns a reference to a nested type of this type.
   *
   * @param name the nested type simple name
   * @return a new class reference for the nested type
   */
  public ClassRef nested(final String name) {
    Names.requireTypeIdentifier(name);
    final List<String> names = new ArrayList<>(this.simpleNames);
    names.add(name);
    return new ClassRef(this.packageName, names);
  }

  private static boolean isPackagePart(final String part) {
    if (part.isEmpty() || !Names.isIdentifier(part)) {
      return false;
    }
    return !Character.isUpperCase(part.codePointAt(0));
  }
}
