package cc.asylum.forgery.model;

import java.util.Objects;
import java.util.Set;

public final class Names {

  private static final Set<String> KEYWORDS = Set.of(
      "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
      "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
      "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
      "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
      "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
      "volatile", "while", "true", "false", "null", "_", "var", "yield", "record", "sealed", "permits",
      "when"
  );

  private Names() {
  }

  public static String requireIdentifier(final String name) {
    Objects.requireNonNull(name, "name");
    if (!isIdentifier(name) || KEYWORDS.contains(name)) {
      throw new IllegalArgumentException("invalid Java identifier: " + name);
    }
    return name;
  }

  public static String requireIdentifierOrNull(final String name) {
    if (name == null) {
      return null;
    }
    return requireIdentifier(name);
  }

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

  public static String requireMethodName(final String name, final boolean constructor) {
    Objects.requireNonNull(name, "name");
    if (constructor && "<init>".equals(name)) {
      return name;
    }
    return requireIdentifier(name);
  }

  public static String requireMethodRefName(final String name) {
    Objects.requireNonNull(name, "name");
    if ("new".equals(name)) {
      return name;
    }
    return requireIdentifier(name);
  }

  public static String requireStaticImportMember(final String member) {
    Objects.requireNonNull(member, "member");
    if ("*".equals(member)) {
      return member;
    }
    return requireIdentifier(member);
  }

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
