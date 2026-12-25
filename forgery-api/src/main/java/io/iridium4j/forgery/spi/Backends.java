package io.iridium4j.forgery.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ServiceLoader;

/**
 * Locates {@link JavaSourceBackend} implementations via {@link ServiceLoader}.
 */
public final class Backends {

  private Backends() {
  }

  /**
   * Loads the sole backend on the classpath.
   *
   * @return the discovered backend
   * @throws IllegalStateException if zero or multiple backends are found
   */
  public static JavaSourceBackend load() {
    return load(classLoader());
  }

  /**
   * Loads the backend with the given id.
   *
   * @param id the backend identifier
   * @return the matching backend
   * @throws IllegalStateException if no backend or more than one matches
   */
  public static JavaSourceBackend load(final String id) {
    Objects.requireNonNull(id, "id");
    return load(id, classLoader());
  }

  /**
   * Loads the backend with the given id using a specific class loader.
   *
   * @param id the backend identifier
   * @param classLoader the loader used to discover services
   * @return the matching backend
   * @throws IllegalStateException if no backend or more than one matches
   */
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

  /**
   * Loads the sole backend visible to the given class loader.
   *
   * @param classLoader the loader used to discover services
   * @return the discovered backend
   * @throws IllegalStateException if zero or multiple backends are found
   */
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
