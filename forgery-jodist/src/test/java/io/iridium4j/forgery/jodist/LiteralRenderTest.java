package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LiteralRenderTest {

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
}
