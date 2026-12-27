package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.jodist.render.JavaFileRenderer;
import io.iridium4j.forgery.spi.JavaSourceBackend;
import com.io7m.jodist.JavaFile;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Filer;

/**
 * {@link JavaSourceBackend} implementation that renders Forgery models with
 * Jodist.
 *
 * <p>The backend is stateless and safe to reuse across threads.
 */
public final class JodistBackend implements JavaSourceBackend {

  /**
   * Returns the backend identifier {@code "jodist"}.
   *
   * @return the backend id
   */
  @Override
  public String id() {
    return "jodist";
  }

  /**
   * Renders the source file to a Java source string.
   *
   * @param file the source file model
   * @return the rendered Java source
   */
  @Override
  public String render(final SourceFile file) {
    final List<JavaFile> javaFiles = JavaFileRenderer.render(file);
    if (javaFiles.size() == 1) {
      return javaFiles.getFirst().toString();
    }

    final StringBuilder builder = new StringBuilder();
    for (int i = 0; i < javaFiles.size(); i++) {
      if (i > 0) {
        builder.append('\n');
      }

      builder.append(javaFiles.get(i));
    }

    return builder.toString();
  }

  /**
   * Renders the source file to the given appendable.
   *
   * @param file the source file model
   * @param out the destination appendable
   * @throws IOException if writing to the appendable fails
   */
  @Override
  public void write(final SourceFile file, final  Appendable out) throws IOException {
    Objects.requireNonNull(out, "out");
    out.append(this.render(file));
  }

  /**
   * Writes the rendered types beneath the given directory.
   *
   * @param file the source file model
   * @param directory the target root directory
   * @throws IOException if a target path escapes the root or writing fails
   */
  @Override
  public void write(final SourceFile file, final Path directory) throws IOException {
    Objects.requireNonNull(directory, "directory");
    final Path root = directory.toAbsolutePath().normalize();
    for (final JavaFile javaFile : JavaFileRenderer.render(file)) {
      final Path target = root.resolve(javaFile.toJavaFileObject().getName()).normalize();
      if (!target.startsWith(root)) {
        throw new IOException("refusing to write outside target directory: " + target);
      }
      javaFile.writeTo(directory);
    }
  }

  /**
   * Writes the rendered types through the annotation processing filer.
   *
   * @param file the source file model
   * @param filer the filer to write to
   * @throws IOException if writing fails
   */
  @Override
  public void write(final SourceFile file, final Filer filer) throws IOException {
    Objects.requireNonNull(filer, "filer");
    for (final JavaFile javaFile : JavaFileRenderer.render(file)) {
      javaFile.writeTo(filer);
    }
  }
}
