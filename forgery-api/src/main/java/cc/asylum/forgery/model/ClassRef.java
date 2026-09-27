package cc.asylum.forgery.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record ClassRef(String packageName, List<String> simpleNames) implements TypeRef {

  public static final ClassRef OBJECT = ClassRef.of(Object.class);
  public static final ClassRef STRING = ClassRef.of(String.class);

  public ClassRef {
    packageName = Names.requirePackage(packageName);
    simpleNames = List.copyOf(Objects.requireNonNull(simpleNames, "simpleNames"));
    if (simpleNames.isEmpty()) {
      throw new IllegalArgumentException("simpleNames must not be empty");
    }
    for (final String simpleName : simpleNames) {
      Names.requireIdentifier(simpleName);
    }
  }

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

  public String simpleName() {
    return this.simpleNames.getLast();
  }

  public String canonicalName() {
    final String joined = String.join(".", this.simpleNames);
    if (this.packageName.isEmpty()) {
      return joined;
    }
    return this.packageName + "." + joined;
  }

  public ClassRef nested(final String name) {
    Names.requireIdentifier(name);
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
