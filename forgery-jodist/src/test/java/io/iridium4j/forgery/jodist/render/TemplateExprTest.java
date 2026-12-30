package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.LocalExpr;
import io.iridium4j.forgery.expr.ParamExpr;
import io.iridium4j.forgery.jodist.JodistBackend;
import io.iridium4j.forgery.model.TypeRef;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TemplateExprTest {

  @Test
  void rendersAllPlaceholderKindsWithAutoImports() {
    final SourceFile file = Forgery.file("com.example.gen", f -> f.class_("Sample", c -> c
      .public_()
      .method("run", m -> m
        .public_()
        .parameter(String.class, "input")
        .body(b -> {
          final LocalExpr items = b.local(
            "items",
            TypeRef.parameterized(TypeRef.of(List.class), TypeRef.STRING),
            Expr.template(
              "$T.of($S, $S, $L)",
              List.class,
              "hello \"world\"\nline2",
              null,
              Expr.invokeStatic(Instant.class, "now").invoke("toString")
            )
          );
          final ParamExpr input = new ParamExpr("input", TypeRef.STRING);
          b.template("$T.requireNonNull($N, $S)", Objects.class, input, "price is $5");
          b.template("$N.size() /* $$literal $L $L $L $L */", items, 42L, 1.5f, 'z', "raw_token");
        }))));

    final String rendered = Forgery.using(new JodistBackend()).render(file);

    assertTrue(rendered.contains("import java.time.Instant;"), rendered);
    assertTrue(rendered.contains("import java.util.List;"), rendered);
    assertTrue(rendered.contains("import java.util.Objects;"), rendered);
    assertTrue(rendered.contains("List.of(\"hello \\\"world\\\"\\n\""), rendered);
    assertTrue(rendered.contains("+ \"line2\", null, Instant.now().toString())"), rendered);
    assertTrue(rendered.contains("Objects.requireNonNull(input, \"price is $5\");"), rendered);
    assertTrue(rendered.contains("items.size() /* $literal 42L 1.5f 'z' raw_token */;"), rendered);
  }

  @Test
  void rendersNestedTemplateExpressionsAndEscapedDollarsDirectly() {
    final Expr inner = Expr.template("$T.of($S)", List.class, "a");
    final Expr outer = Expr.template("$$cost = $L.size() + $L", inner, 7);

    assertEquals("$cost = java.util.List.of(\"a\").size() + 7", ExprRenderer.render(outer).toString());
  }
}
