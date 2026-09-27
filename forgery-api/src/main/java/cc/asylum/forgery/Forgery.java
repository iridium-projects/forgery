package cc.asylum.forgery;

import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.spi.JavaSourceBackend;
import cc.asylum.forgery.type.AnnotationBuilder;
import cc.asylum.forgery.type.ClassBuilder;
import cc.asylum.forgery.type.EnumBuilder;
import cc.asylum.forgery.type.InterfaceBuilder;
import cc.asylum.forgery.type.RecordBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;
import javax.annotation.processing.Filer;

public final class Forgery {

  private Forgery() {
  }

  public static Bound using(final JavaSourceBackend backend) {
    Objects.requireNonNull(backend, "backend");
    return new Bound(backend);
  }

  public static SourceFile file(final String packageName, final Consumer<SourceFileBuilder> configure) {
    Objects.requireNonNull(configure, "configure");
    final SourceFileBuilder builder = new SourceFileBuilder(packageName);
    configure.accept(builder);

    return builder.build();
  }

  public static ClassBuilder class_(final String name) {
    return new ClassBuilder(name);
  }

  public static InterfaceBuilder interface_(final String name) {
    return new InterfaceBuilder(name);
  }

  public static RecordBuilder record_(final String name) {
    return new RecordBuilder(name);
  }

  public static EnumBuilder enum_(final String name) {
    return new EnumBuilder(name);
  }

  public static AnnotationBuilder annotation_(final String name) {
    return new AnnotationBuilder(name);
  }

  public static TypeRef type(final Class<?> type) {
    return TypeRef.of(type);
  }

  public static TypeRef type(final String name) {
    return TypeRef.of(name);
  }

  public static final class Bound {

    private final JavaSourceBackend backend;

    private Bound(final JavaSourceBackend backend) {
      this.backend = backend;
    }

    public SourceFile file(final String packageName, final Consumer<SourceFileBuilder> configure) {
      return Forgery.file(packageName, configure);
    }

    public String render(final SourceFile file) {
      Objects.requireNonNull(file, "file");
      return this.backend.render(file);
    }

    public void writeTo(final SourceFile file, final Appendable out) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, out);
    }

    public void writeTo(final SourceFile file, final Path directory) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, directory);
    }

    public void writeTo(final SourceFile file, final Filer filer) throws IOException {
      Objects.requireNonNull(file, "file");
      this.backend.write(file, filer);
    }

    public JavaSourceBackend backend() {
      return this.backend;
    }
  }
}
