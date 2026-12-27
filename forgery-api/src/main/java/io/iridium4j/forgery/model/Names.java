package io.iridium4j.forgery.model;

import java.util.Objects;
import java.util.Set;

/**
 * Validation helpers for Java identifiers, package names and method names.
 *
 * <p>These methods reject empty, malformed or reserved names before they reach
 * a renderer.
 */
public final class Names {

  private static final Set<String> RESERVED_KEYWORDS = Set.of(
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
    "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
    "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
    "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
    "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
    "volatile", "while", "_", "true", "false", "null"
  );

  private static final Set<String> RESTRICTED_TYPE_IDENTIFIERS = Set.of(
    "var", "yield", "record", "sealed", "permits"
  );

  private Names() {
  }

  /**
   * Validates and returns a Java identifier.
   *
   * @param name the candidate name
   * @return the validated name
   * @throws IllegalArgumentException if the name is not a valid identifier or
   *     is a reserved keyword
   */
  public static String requireIdentifier(final String name) {
    Objects.requireNonNull(name, "name");
    if (!isIdentifier(name) || RESERVED_KEYWORDS.contains(name)) {
      throw new IllegalArgumentException("invalid Java identifier: " + name);
    }
    return name;
  }

  /**
   * Validates and returns a Java type identifier.
   *
   * <p>Rejects reserved keywords as well as Java's restricted type identifiers
   * ({@code var}, {@code yield}, {@code record}, {@code sealed}, {@code permits}).
   *
   * @param name the candidate type name
   * @return the validated type name
   * @throws IllegalArgumentException if the name is not a valid type identifier
   */
  public static String requireTypeIdentifier(final String name) {
    requireIdentifier(name);
    if (RESTRICTED_TYPE_IDENTIFIERS.contains(name)) {
      throw new IllegalArgumentException("invalid Java type identifier: " + name);
    }
    return name;
  }

  /**
   * Validates a Java identifier, allowing {@code null}.
   *
   * @param name the candidate name, or {@code null}
   * @return the validated name, or {@code null}
   * @throws IllegalArgumentException if a non-null name is invalid
   */
  public static String requireIdentifierOrNull(final String name) {
    if (name == null) {
      return null;
    }
    return requireIdentifier(name);
  }

  /**
   * Validates a dotted package name.
   *
   * @param packageName the package name, possibly empty
   * @return the validated package name
   * @throws IllegalArgumentException if the package name is malformed
   */
  public static String requirePackage(final String packageName) {
    Objects.requireNonNull(packageName, "packageName");
    if (packageName.isEmpty()) {
      return packageName;
    }

    int start = 0;
    for (int i = 0; i <= packageName.length(); i++) {
      if (i == packageName.length() || packageName.charAt(i) == '.') {
        if (i == start) {
          throw new IllegalArgumentException("invalid package name: " + packageName);
        }
        requireIdentifier(packageName.substring(start, i));
        start = i + 1;
      }
    }

    return packageName;
  }

  /**
   * Validates a method name, allowing {@code <init>} for constructors.
   *
   * @param name the method name
   * @param constructor whether {@code <init>} is permitted
   * @return the validated name
   * @throws IllegalArgumentException if the name is invalid
   */
  public static String requireMethodName(final String name, final boolean constructor) {
    Objects.requireNonNull(name, "name");
    if (constructor && "<init>".equals(name)) {
      return name;
    }
    return requireIdentifier(name);
  }

  /**
   * Validates a method reference name, allowing {@code new}.
   *
   * @param name the method reference name
   * @return the validated name
   * @throws IllegalArgumentException if the name is invalid
   */
  public static String requireMethodRefName(final String name) {
    Objects.requireNonNull(name, "name");
    if ("new".equals(name)) {
      return name;
    }
    return requireIdentifier(name);
  }

  /**
   * Validates a static import member name, allowing {@code *}.
   *
   * @param member the member name
   * @return the validated name
   * @throws IllegalArgumentException if the name is invalid
   */
  public static String requireStaticImportMember(final String member) {
    Objects.requireNonNull(member, "member");
    if ("*".equals(member)) {
      return member;
    }
    return requireIdentifier(member);
  }

  /**
   * Tests whether the given text is a syntactically valid Java identifier.
   *
   * @param name the candidate text
   * @return {@code true} if the text is a valid identifier
   */
  public static boolean isIdentifier(final String name) {
    if (name.isEmpty()) {
      return false;
    }

    final int first = name.codePointAt(0);
    if (!Character.isJavaIdentifierStart(first)) {
      return false;
    }

    for (int i = Character.charCount(first); i < name.length(); ) {
      final int cp = name.codePointAt(i);
      if (!Character.isJavaIdentifierPart(cp)) {
        return false;
      }
      i += Character.charCount(cp);
    }

    return true;
  }
}
