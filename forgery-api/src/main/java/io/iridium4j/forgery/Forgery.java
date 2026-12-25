package io.iridium4j.forgery;

import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.spi.JavaSourceBackend;
import io.iridium4j.forgery.type.AnnotationBuilder;
import io.iridium4j.forgery.type.ClassBuilder;
import io.iridium4j.forgery.type.EnumBuilder;
import io.iridium4j.forgery.type.InterfaceBuilder;
import io.iridium4j.forgery.type.RecordBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.processing.Filer;

/**
 * Entry point for building and rendering Java source files.
 *
 * <p>Provides static factories for file descriptions and type builders, and a
 * {@link Bound} handle for rendering through a specific
 * {@link JavaSourceBackend}.
 */
public final class Forgery {

  private Forgery() {
  }

  /**
   * Binds the given backend for convenient rendering.
   *
   * @param backend the backend to use
   * @return a bound rendering handle
   */
  public static Bound using(final JavaSourceBackend backend) {
    Objects.requireNonNull(backend, "backend");
    return new Bound(backend);
  }

  /**
   * Builds a source file in the given package by configuring a builder.
   *
   * @param packageName the target package
   * @param configure callback that populates the file
   * @return the built source file
   */
  public static SourceFile file(final String packageName, final Consumer<SourceFileBuilder> configure) {
    Objects.requireNonNull(configure, "configure");
    final SourceFileBuilder builder = new SourceFileBuilder(packageName);
    configure.accept(builder);

    return builder.build();
  }

  /** Creates a builder for a class with the given simple name. */
  public static ClassBuilder class_(final String name) {
    return new ClassBuilder(name);
  }

  /** Creates a builder for an interface with the given simple name. */
  public static InterfaceBuilder interface_(final String name) {
    return new InterfaceBuilder(name);
  }

  /** Creates a builder for a record with the given simple name. */
  public static RecordBuilder record_(final String name) {
    return new RecordBuilder(name);
  }

  /** Creates a builder for an enum with the given simple name. */
  public static EnumBuilder enum_(final String name) {
    return new EnumBuilder(name);
  }

  /** Creates a builder for an annotation type with the given simple name. */
  public static AnnotationBuilder annotation_(final String name) {
    return new AnnotationBuilder(name);
  }

  /** Returns a type reference for the given class. */
  public static TypeRef type(final Class<?> type) {
    return TypeRef.of(type);
  }

  /** Returns a type reference for the given type name. */
  public static TypeRef type(final String name) {
    return TypeRef.of(name);
  }

  /**
   * A rendering handle bound to a specific {@link JavaSourceBackend}.
   */
  public static final class Bound {

    private final JavaSourceBackend backend;

    private Bound(final JavaSourceBackend backend) {
      this.backend = backend;
    }

    /** Builds a source file, delegating to {@link Forgery#file}. */
    public SourceFile file(final String packageName, final Consumer<SourceFileBuilder> configure) {
      return Forgery.file(packageName, configure);
    }

    /** Renders the file to source text using the bound backend. */
    public String render(final SourceFile file) {
      Objects.requireNonNull(file, "file");
      return this.backend.render(file);
    }

    /** Writes the file to the given appendable using the bound backend. */
    public void writeTo(final SourceFile file, final Appendable out) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, out);
    }

    /** Writes the file into the given directory using the bound backend. */
    public void writeTo(final SourceFile file, final Path directory) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, directory);
    }

    /** Writes the file through an annotation-processing {@link Filer}. */
    public void writeTo(final SourceFile file, final Filer filer) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, filer);
    }

    /** Returns the bound backend. */
    public JavaSourceBackend backend() {
      return this.backend;
    }
  }
}
