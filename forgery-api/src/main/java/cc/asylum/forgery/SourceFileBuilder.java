package cc.asylum.forgery;

import cc.asylum.forgery.model.Javadoc;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.StaticImport;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.AnnotationBuilder;
import cc.asylum.forgery.type.ClassBuilder;
import cc.asylum.forgery.type.EnumBuilder;
import cc.asylum.forgery.type.InterfaceBuilder;
import cc.asylum.forgery.type.RecordBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Fluent builder for a {@link SourceFile}.
 *
 * <p>Accumulates top-level types, static imports and a file comment, then
 * produces an immutable {@link SourceFile} via {@link #build()}.
 */
public final class SourceFileBuilder {

  private final String packageName;
  private final List<TypeDecl> types = new ArrayList<>();
  private final List<StaticImport> staticImports = new ArrayList<>();
  private Javadoc fileComment;
  private boolean skipJavaLangImports;

  /** Creates a builder targeting the given package. */
  public SourceFileBuilder(final String packageName) {
    this.packageName = Names.requirePackage(packageName);
  }

  /** Adds a class type built by the given callback. */
  public SourceFileBuilder class_(final String name, final Consumer<ClassBuilder> configure) {
    final ClassBuilder builder = new ClassBuilder(name);
    configure.accept(builder);
    this.types.add(builder.build());
    return this;
  }

  /** Adds an interface type built by the given callback. */
  public SourceFileBuilder interface_(final String name, final Consumer<InterfaceBuilder> configure) {
    final InterfaceBuilder builder = new InterfaceBuilder(name);
    configure.accept(builder);
    this.types.add(builder.build());
    return this;
  }

  /** Adds a record type built by the given callback. */
  public SourceFileBuilder record_(final String name, final Consumer<RecordBuilder> configure) {
    final RecordBuilder builder = new RecordBuilder(name);
    configure.accept(builder);
    this.types.add(builder.build());
    return this;
  }

  /** Adds an enum type built by the given callback. */
  public SourceFileBuilder enum_(final String name, final Consumer<EnumBuilder> configure) {
    final EnumBuilder builder = new EnumBuilder(name);
    configure.accept(builder);
    this.types.add(builder.build());
    return this;
  }

  /** Adds an annotation type built by the given callback. */
  public SourceFileBuilder annotation_(final String name, final Consumer<AnnotationBuilder> configure) {
    final AnnotationBuilder builder = new AnnotationBuilder(name);
    configure.accept(builder);
    this.types.add(builder.build());
    return this;
  }

  /** Adds a static import of {@code member} from the given type. */
  public SourceFileBuilder staticImport(final TypeRef type, final String member) {
    this.staticImports.add(new StaticImport(type, member));
    return this;
  }

  /** Adds a static import of {@code member} from the given class. */
  public SourceFileBuilder staticImport(final Class<?> type, final String member) {
    return this.staticImport(TypeRef.of(type), member);
  }

  /** Sets the file-level Javadoc comment. */
  public SourceFileBuilder fileComment(final String text) {
    this.fileComment = new Javadoc(text);
    return this;
  }

  /** Requests that imports from {@code java.lang} be omitted. */
  public SourceFileBuilder skipJavaLangImports() {
    this.skipJavaLangImports = true;
    return this;
  }

  /** Builds the immutable {@link SourceFile}. */
  public SourceFile build() {
    return new SourceFile(
        this.packageName,
        this.types,
        this.staticImports,
        Optional.ofNullable(this.fileComment),
        this.skipJavaLangImports
    );
  }
}
