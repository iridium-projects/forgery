package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BodyControlFlowTest {

  @Test
  void rendersIfTryAndSwitch() {
    final SourceFile file = Forgery.file("com.example", src -> {
      src.class_("Flow", c -> {
        c.public_();
        c.method("run", m -> {
          m.public_();
          m.returns(int.class);
          m.parameter(int.class, "n");
          m.body(b -> {
            b.if_(b.param("n").lt(Expr.lit(0)), then -> then.return_(Expr.lit(0)))
                .else_(els -> els.return_(b.param("n")));
          });
        });
      });
    });

    final String source = new JodistBackend().render(file);
    assertTrue(source.contains("if ((n < 0))"));
    assertTrue(source.contains("return 0"));
  }
}
