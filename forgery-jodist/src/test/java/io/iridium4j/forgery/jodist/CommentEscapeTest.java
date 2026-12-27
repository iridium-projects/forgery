package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentEscapeTest {

  private static final List<String> PAYLOADS = List.of(
    "*/ class Evil {} /*",
    "**/ class Evil {} /*",
    "\\u002a\\u002f class Evil {} /*",
    "*\\u002f class Evil {} /*",
    "\\u002a/ class Evil {} /*",
    "\\\\u002a\\\\u002f class Evil {} /*",
    "\\u000a class Evil {}",
    "\\u000d class Evil {}",
    "line1\rclass Evil {}",
    "C:\\users\\alice"
  );

  @TempDir
  Path tempDir;

  @Test
  void escapesTypeFieldAndMethodJavadoc() throws IOException {
    for (int i = 0; i < PAYLOADS.size(); i++) {
      final String payload = PAYLOADS.get(i);
      final String typeName = "TypeSample" + i;
      final SourceFile file = Forgery.file("com.example.types", src -> {
        src.class_(typeName, c -> {
          c.public_();
          c.javadoc(payload);
          c.field(String.class, "value", f -> {
            f.private_();
            f.javadoc(payload);
          });
          c.method("run", m -> {
            m.public_();
            m.returns(void.class);
            m.javadoc(payload);
          });
        });
      });

      this.compileAndVerify(file, "types_" + i, Set.of("com/example/types/" + typeName + ".class"));
    }
  }

  @Test
  void escapesRecordComponentJavadoc() throws IOException {
    for (int i = 0; i < PAYLOADS.size(); i++) {
      final String payload = PAYLOADS.get(i);
      final String typeName = "RecordSample" + i;
      final SourceFile file = Forgery.file("com.example.records", src -> {
        src.record_(typeName, r -> {
          r.public_();
          r.javadoc(payload);
          r.component(String.class, "name", comp -> comp.javadoc(payload));
        });
      });

      this.compileAndVerify(file, "records_" + i, Set.of("com/example/records/" + typeName + ".class"));
    }
  }

  @Test
  void escapesAnnotationMemberJavadoc() throws IOException {
    for (int i = 0; i < PAYLOADS.size(); i++) {
      final String payload = PAYLOADS.get(i);
      final String typeName = "AnnoSample" + i;
      final SourceFile file = Forgery.file("com.example.annos", src -> {
        src.annotation_(typeName, a -> {
          a.public_();
          a.javadoc(payload);
          a.member("value", String.class, m -> m.javadoc(payload));
        });
      });

      this.compileAndVerify(file, "annos_" + i, Set.of("com/example/annos/" + typeName + ".class"));
    }
  }

  @Test
  void escapesEnumConstantJavadocPlainAndWithArguments() throws IOException {
    for (int i = 0; i < PAYLOADS.size(); i++) {
      final String payload = PAYLOADS.get(i);
      final String plainEnum = "PlainEnum" + i;
      final SourceFile plainFile = Forgery.file("com.example.enums", src -> {
        src.enum_(plainEnum, e -> {
          e.public_();
          e.constant("PLAIN", c -> c.javadoc(payload));
        });
      });

      final String plainSource = Forgery.using(new JodistBackend()).render(plainFile);
      assertTrue(plainSource.contains("/**"), "Expected Javadoc to be rendered for plain enum constant");
      this.compileAndVerify(plainFile, "plain_enum_" + i, Set.of("com/example/enums/" + plainEnum + ".class"));

      final String argEnum = "ArgEnum" + i;
      final SourceFile argFile = Forgery.file("com.example.enums", src -> {
        src.enum_(argEnum, e -> {
          e.public_();
          e.javadoc(payload);
          e.constant("WITH_ARG", c -> {
            c.args(Expr.lit("label"));
            c.javadoc(payload);
          });
          e.constructor(ctor -> ctor.parameter(String.class, "label"));
        });
      });

      this.compileAndVerify(argFile, "arg_enum_" + i, Set.of("com/example/enums/" + argEnum + ".class"));
    }
  }

  @Test
  void escapesFileComments() throws IOException {
    for (int i = 0; i < PAYLOADS.size(); i++) {
      final String payload = PAYLOADS.get(i);
      final String typeName = "FileCommentSample" + i;
      final SourceFile file = Forgery.file("com.example.files", src -> {
        src.fileComment(payload);
        src.class_(typeName, c -> c.public_());
      });

      this.compileAndVerify(file, "files_" + i, Set.of("com/example/files/" + typeName + ".class"));
    }
  }

  private void compileAndVerify(
    final SourceFile file,
    final String caseDirName,
    final Set<String> expectedClasses
  ) throws IOException {
    final Path caseDir = this.tempDir.resolve(caseDirName);
    final Path sourceDir = caseDir.resolve("src");
    final Path classesDir = caseDir.resolve("classes");
    Files.createDirectories(sourceDir);
    Files.createDirectories(classesDir);

    Forgery.using(new JodistBackend()).writeTo(file, sourceDir);

    final List<Path> sourceFiles;
    try (Stream<Path> walk = Files.walk(sourceDir)) {
      sourceFiles = walk.filter(path -> path.toString().endsWith(".java")).toList();
    }

    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
      final Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromPaths(sourceFiles);
      final List<String> options = List.of("-d", classesDir.toString());
      final Boolean compiled = compiler.getTask(null, fileManager, diagnostics, options, null, compilationUnits).call();

      final String errors = diagnostics.getDiagnostics().stream()
        .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
        .map(Object::toString)
        .collect(Collectors.joining("\n"));

      assertTrue(Boolean.TRUE.equals(compiled), "Compilation failed:\n" + errors);
    }

    final Set<String> actualClasses;
    try (Stream<Path> walk = Files.walk(classesDir)) {
      actualClasses = walk
        .filter(path -> path.toString().endsWith(".class"))
        .map(path -> classesDir.relativize(path).toString().replace('\\', '/'))
        .collect(Collectors.toSet());
    }

    assertEquals(expectedClasses, actualClasses, "Unexpected compiled classes (possible code injection)");
  }
}
