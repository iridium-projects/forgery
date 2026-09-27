package cc.asylum.forgery.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

public final class Backends {

  private Backends() {
  }

  public static JavaSourceBackend load() {
    return load(classLoader());
  }

  public static JavaSourceBackend load(final String id) {
    Objects.requireNonNull(id, "id");
    return load(id, classLoader());
  }

  public static JavaSourceBackend load(final String id, final ClassLoader classLoader) {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(classLoader, "classLoader");

    final List<JavaSourceBackend> found = all(classLoader).stream()
        .filter(backend -> id.equals(backend.id()))
        .toList();

    if (found.isEmpty()) {
      throw new IllegalStateException("no JavaSourceBackend with id '" + id + "'");
    }

    if (found.size() > 1) {
      throw new IllegalStateException("multiple JavaSourceBackends with id '" + id + "'");
    }

    return found.getFirst();
  }

  public static JavaSourceBackend load(final ClassLoader classLoader) {
    Objects.requireNonNull(classLoader, "classLoader");

    final List<JavaSourceBackend> found = all(classLoader);

    if (found.isEmpty()) {
      throw new IllegalStateException("no JavaSourceBackend on classpath");
    }

    if (found.size() > 1) {
      throw new IllegalStateException("multiple JavaSourceBackends on classpath; pass one explicitly or load by id");
    }

    return found.getFirst();
  }

  private static ClassLoader classLoader() {
    final ClassLoader context = Thread.currentThread().getContextClassLoader();
    if (context != null) {
      return context;
    }

    final ClassLoader current = Backends.class.getClassLoader();
    if (current != null) {
      return current;
    }

    return ClassLoader.getSystemClassLoader();
  }

  private static List<JavaSourceBackend> all(final ClassLoader classLoader) {
    final List<JavaSourceBackend> found = new ArrayList<>();

    for (final JavaSourceBackend backend : ServiceLoader.load(JavaSourceBackend.class, classLoader)) {
      found.add(backend);
    }

    return found;
  }
}
