package io.iridium4j.forgery.jodist;

import io.iridium4j.forgery.Forgery;
import io.iridium4j.forgery.SourceFile;
import io.iridium4j.forgery.expr.Expr;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HelloWorldTest {

  @Test
  void rendersHelloWorld() {
    final SourceFile file = Forgery.file("com.example", src -> {
      src.class_("HelloWorld", c -> {
        c.public_().final_();
        c.method("main", m -> {
          m.public_().static_();
          m.returns(void.class);
          m.parameter(String[].class, "args");
          m.body(b -> {
            b.invoke(Expr.staticField(System.class, "out"), "println", Expr.lit("Hello, Forgery!"));
            b.return_();
          });
        });
      });
    });

    final String source = file.render();
    assertTrue(source.contains("package com.example;"));
    assertTrue(source.contains("public final class HelloWorld"));
    assertTrue(source.contains("public static void main(String[] args)"));
    assertTrue(source.contains("System.out.println(\"Hello, Forgery!\")"));
  }
}
