package cc.asylum.forgery.spi;

import cc.asylum.forgery.SourceFile;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.processing.Filer;

public interface JavaSourceBackend {

  String id();

  String render(final SourceFile file);

  void write(final SourceFile file, final Appendable out) throws IOException;

  void write(final SourceFile file, final Path directory) throws IOException;

  void write(final SourceFile file, final Filer filer) throws IOException;
}
