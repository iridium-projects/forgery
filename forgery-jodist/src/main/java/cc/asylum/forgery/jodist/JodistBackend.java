package cc.asylum.forgery.jodist;

import cc.asylum.forgery.SourceFile;
import cc.asylum.forgery.jodist.render.JavaFileRenderer;
import cc.asylum.forgery.spi.JavaSourceBackend;
import com.io7m.jodist.JavaFile;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import javax.annotation.processing.Filer;

public final class JodistBackend implements JavaSourceBackend {

  @Override
  public String id() {
    return "jodist";
  }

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

  @Override
  public void write(final SourceFile file, final Appendable out) throws IOException {
    Objects.requireNonNull(out, "out");
    out.append(this.render(file));
  }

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

  @Override
  public void write(final SourceFile file, final Filer filer) throws IOException {
    Objects.requireNonNull(filer, "filer");
    for (final JavaFile javaFile : JavaFileRenderer.render(file)) {
      javaFile.writeTo(filer);
    }
  }
}
