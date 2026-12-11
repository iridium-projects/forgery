package cc.asylum.forgery.jodist.render;

import cc.asylum.forgery.SourceFile;
import cc.asylum.forgery.model.ClassRef;
import cc.asylum.forgery.model.StaticImport;
import cc.asylum.forgery.model.TypeDecl;
import cc.asylum.forgery.model.TypeRef;
import com.io7m.jodist.ClassName;
import com.io7m.jodist.JavaFile;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts a Forgery {@link SourceFile} model into Jodist Java files.
 */
public final class JavaFileRenderer {

  private JavaFileRenderer() {
  }

  /**
   * Renders every type in the source file as its own Jodist Java file.
   *
   * @param file the source file model
   * @return an immutable list of Java files, one per type
   */
  public static List<JavaFile> render(final SourceFile file) {
    final List<JavaFile> files = new ArrayList<>();

    for (final TypeDecl type : file.types()) {
      final JavaFile.Builder builder = JavaFile.builder(file.packageName(), TypeRenderer.render(type));
      file.fileComment().ifPresent(comment -> builder.addFileComment("$L", comment.text()));

      if (file.skipJavaLangImports()) {
        builder.skipJavaLangImports(true);
      }

      for (final StaticImport staticImport : file.staticImports()) {
        builder.addStaticImport(className(staticImport.type()), staticImport.member());
      }

      files.add(builder.build());
    }

    return List.copyOf(files);
  }

  private static ClassName className(final TypeRef type) {
    if (type instanceof ClassRef classRef) {
      return TypeNames.className(classRef);
    }

    throw new IllegalStateException("static import type must be a class: " + type);
  }
}
