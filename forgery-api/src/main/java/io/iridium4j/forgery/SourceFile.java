package io.iridium4j.forgery;

import io.iridium4j.forgery.model.Javadoc;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.StaticImport;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.spi.Backends;
import io.iridium4j.forgery.spi.JavaSourceBackend;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.processing.Filer;

/**
 * An immutable description of a single Java source file.
 *
 * @param packageName the file's package
 * @param types the top-level type declarations
 * @param staticImports the static imports to emit
 * @param fileComment an optional file-level Javadoc comment
 * @param skipJavaLangImports whether to omit imports from {@code java.lang}
 */
public record SourceFile(
    String packageName,
    List<TypeDecl> types,
    List<StaticImport> staticImports,
    Optional<Javadoc> fileComment,
    boolean skipJavaLangImports
) {

  /** Canonical constructor; validates and defensively copies the components. */
  public SourceFile {
    packageName = Names.requirePackage(packageName);
    types = List.copyOf(Objects.requireNonNull(types, "types"));
    staticImports = List.copyOf(Objects.requireNonNull(staticImports, "staticImports"));
    Objects.requireNonNull(fileComment, "fileComment");
  }

  /** Renders this file using the backend discovered on the classpath. */
  public String render() {
    return this.render(Backends.load());
  }

  /** Renders this file to source text using the given backend. */
  public String render(final JavaSourceBackend backend) {
    Objects.requireNonNull(backend, "backend");
    return backend.render(this);
  }

  /** Writes this file to {@code out} using the classpath backend. */
  public void writeTo(final Appendable out) throws IOException {
    this.writeTo(out, Backends.load());
  }

  /** Writes this file to {@code out} using the given backend. */
  public void writeTo(final Appendable out, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(out, "out");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, out);
  }

  /** Writes this file into {@code directory} using the classpath backend. */
  public void writeTo(final Path directory) throws IOException {
    this.writeTo(directory, Backends.load());
  }

  /** Writes this file into {@code directory} using the given backend. */
  public void writeTo(final Path directory, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(directory, "directory");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, directory);
  }

  /** Writes this file through a {@link Filer} using the classpath backend. */
  public void writeTo(final Filer filer) throws IOException {
    this.writeTo(filer, Backends.load());
  }

  /** Writes this file through a {@link Filer} using the given backend. */
  public void writeTo(final Filer filer, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(filer, "filer");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, filer);
  }

  /** Returns a short debug string naming the package. */
  @Override
  public String toString() {
    return "SourceFile[" + this.packageName + "]";
  }
}
