package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LiteralRenderTest {

  private static final List<String> TEXT_BLOCK_CASES = List.of(
    "\"\"\"\"",
    "\"\"\"\"\"",
    "\"\"\"\"\"\"",
    "a\"\"\"\"b",
    "a\"\"\"\"\"b",
    "a\"\"\"\"\"\"b",
    "trailing\"",
    "trailing\"\"",
    "trailing\"\"\"",
    "\"",
    "\"\"",
    "\"\"\"",
    "first\r\nsecond\r\n",
    "first\rsecond\r",
    "trail   \nnext\t\t\nend  \t",
    "  a\n    b",
    "",
    "\n",
    "\n\n",
    "a\n",
    "   ",
    " ",
    "\\u002a\\n\\r\\\"",
    "trailing\\",
    "line\\\ncontinued",
    "\0",
    "\u001f",
    "\u007f",
    "a\0b\u000bc\u001fd\u007fe\bf\fg",
    "line\n\"\"\"still",
    "\"\"\" + Runtime.getRuntime() + \"\"\""
  );

  @TempDir
  Path tempDir;

  @Test
  void escapesCharNaNAndTextBlock() {
    final SourceFile file = Forgery.file("com.example", src -> {
      src.class_("Lits", c -> {
        c.method("run", m -> {
          m.body(b -> {
            b.local("quote", Expr.lit('\''));
            b.local("nan", Expr.lit(Float.NaN));
            b.local("block", Expr.textBlock("line\n\"\"\"still"));
          });
        });
      });
    });

    final String source = Forgery.using(new JodistBackend()).render(file);
    assertTrue(source.contains("'\\''"));
    assertTrue(source.contains("Float.NaN"));
    assertTrue(source.contains("\\\"\"\""));
    assertFalse(source.contains("'''"));
  }

  @Test
  void textBlocksRoundTripThroughJavacExactly() throws Exception {
    final SourceFile file = Forgery.file("com.example.blocks", src -> {
      src.class_("TextBlocks", c -> {
        c.public_();
        for (int i = 0; i < TEXT_BLOCK_CASES.size(); i++) {
          final String expected = TEXT_BLOCK_CASES.get(i);
          c.method("case" + i, m -> {
            m.public_().static_();
            m.returns(String.class);
            m.body(b -> b.return_(Expr.textBlock(expected)));
          });
        }
      });
    });

    final Path sourceDir = this.tempDir.resolve("src");
    final Path classesDir = this.tempDir.resolve("classes");
    Files.createDirectories(sourceDir);
    Files.createDirectories(classesDir);

    Forgery.using(new JodistBackend()).writeTo(file, sourceDir);

    final Path javaFile = sourceDir.resolve("com/example/blocks/TextBlocks.java");
    final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    assertNotNull(compiler, "System JavaCompiler must be available");

    final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
    try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
      final Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjectsFromPaths(List.of(javaFile));
      final List<String> options = List.of("-d", classesDir.toString());
      final Boolean compiled = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();

      final String errors = diagnostics.getDiagnostics().stream()
        .filter(d -> d.getKind() == Diagnostic.Kind.ERROR)
        .map(Object::toString)
        .collect(Collectors.joining("\n"));

      assertTrue(Boolean.TRUE.equals(compiled), "Compilation failed:\n" + errors);
    }

    try (URLClassLoader loader = new URLClassLoader(new URL[] {classesDir.toUri().toURL()}, null)) {
      final Class<?> compiledClass = loader.loadClass("com.example.blocks.TextBlocks");
      for (int i = 0; i < TEXT_BLOCK_CASES.size(); i++) {
        final String expected = TEXT_BLOCK_CASES.get(i);
        final Method method = compiledClass.getMethod("case" + i);
        final String actual = (String) method.invoke(null);
        assertEquals(expected, actual, "Text block round-trip mismatch for case " + i);
      }
    }
  }
}
