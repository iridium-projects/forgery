package cc.asylum.forgery;

import cc.asylum.forgery.model.Javadoc;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.StaticImport;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.spi.Backends;
import cc.asylum.forgery.spi.JavaSourceBackend;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.processing.Filer;

public record SourceFile(
    String packageName,
    List<TypeDecl> types,
    List<StaticImport> staticImports,
    Optional<Javadoc> fileComment,
    boolean skipJavaLangImports
) {

  public SourceFile {
    packageName = Names.requirePackage(packageName);
    types = List.copyOf(Objects.requireNonNull(types, "types"));
    staticImports = List.copyOf(Objects.requireNonNull(staticImports, "staticImports"));
    Objects.requireNonNull(fileComment, "fileComment");
  }

  public String render() {
    return this.render(Backends.load());
  }

  public String render(final JavaSourceBackend backend) {
    Objects.requireNonNull(backend, "backend");
    return backend.render(this);
  }

  public void writeTo(final Appendable out) throws IOException {
    this.writeTo(out, Backends.load());
  }

  public void writeTo(final Appendable out, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(out, "out");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, out);
  }

  public void writeTo(final Path directory) throws IOException {
    this.writeTo(directory, Backends.load());
  }

  public void writeTo(final Path directory, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(directory, "directory");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, directory);
  }

  public void writeTo(final Filer filer) throws IOException {
    this.writeTo(filer, Backends.load());
  }

  public void writeTo(final Filer filer, final JavaSourceBackend backend) throws IOException {
    Objects.requireNonNull(filer, "filer");
    Objects.requireNonNull(backend, "backend");
    backend.write(this, filer);
  }

  @Override
  public String toString() {
    return "SourceFile[" + this.packageName + "]";
  }
}
