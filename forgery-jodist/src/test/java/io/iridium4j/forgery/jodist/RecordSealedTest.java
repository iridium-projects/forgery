package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.TypeRef;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordSealedTest {

  @Test
  void rendersRecordAndSealed() {
    final SourceFile file = Forgery.file("com.example", src -> {
      src.interface_("Shape", i -> {
        i.public_().sealed_();
        i.permits("Circle");
        i.permits("Box");
      });
      src.record_("Circle", r -> {
        r.public_();
        r.implements_(TypeRef.of("com.example.Shape"));
        r.component(double.class, "radius");
        r.compactConstructor(c -> {
          c.public_();
          c.body(b -> {
            b.if_(b.param("radius").lt(Expr.lit(0)), then -> {
              then.throw_(Expr.new_(IllegalArgumentException.class, Expr.lit("negative")));
            });
          });
        });
      });
    });

    final String source = new JodistBackend().render(file);
    assertTrue(source.contains("sealed interface Shape"));
    assertTrue(source.contains("permits"));
    assertTrue(source.contains("record Circle"));
    assertTrue(source.contains("double radius"));
  }
}
