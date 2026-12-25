package io.iridium4j.forgery.spi;

import io.iridium4j.forgery.SourceFile;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.processing.Filer;

/**
 * Service-provider interface for rendering {@link SourceFile}s to Java source.
 *
 * <p>Implementations are discovered through {@link Backends}.
 */
public interface JavaSourceBackend {

  /** Returns the stable identifier for this backend. */
  String id();

  /** Renders the given file to source text. */
  String render(final SourceFile file);

  /** Writes the given file to an appendable. */
  void write(final SourceFile file, final Appendable out) throws IOException;

  /** Writes the given file into a directory. */
  void write(final SourceFile file, final Path directory) throws IOException;

  /** Writes the given file through an annotation-processing {@link Filer}. */
  void write(final SourceFile file, final Filer filer) throws IOException;
}
