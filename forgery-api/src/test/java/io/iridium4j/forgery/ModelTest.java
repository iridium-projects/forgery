package io.iridium4j.forgery;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.MethodRefExpr;
import io.iridium4j.forgery.model.ClassRef;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.stmt.IfStmt;

import javax.lang.model.element.Modifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelTest {

  @Test
  void classDeclCapturesMembers() {
    final TypeDecl decl = Forgery.class_("Hello")
      .public_()
      .final_()
      .method("main", m -> {
        m.public_().static_();
        m.returns(void.class);
        m.parameter(String[].class, "args");
        m.body(b -> {
          b.invoke(Expr.staticField(System.class, "out"), "println", Expr.lit("hi"));
          b.return_();
        });
      })
      .build();

    assertEquals(TypeKind.CLASS, decl.kind());
    assertEquals("Hello", decl.name());
    assertTrue(decl.modifiers().contains(Modifier.PUBLIC));
    assertEquals(1, decl.methods().size());
    assertEquals("main", decl.methods().getFirst().name());
    assertEquals(2, decl.methods().getFirst().body().size());
  }

  @Test
  void typeRefOfClassAndPrimitive() {
    assertEquals(TypeRef.INT, TypeRef.of(int.class));
    assertEquals("String", TypeRef.of(String.class) instanceof io.iridium4j.forgery.model.ClassRef classRef
      ? classRef.simpleName()
      : null);
  }

  @Test
  void classRefParsesNestedTypes() {
    final ClassRef entry = ClassRef.of("java.util.Map.Entry");
    assertEquals("java.util", entry.packageName());
    assertEquals(java.util.List.of("Map", "Entry"), entry.simpleNames());
    assertEquals("java.util.Map.Entry", entry.canonicalName());
  }

  @Test
  void classRefFromClassKeepsNesting() {
    final ClassRef entry = ClassRef.of(java.util.Map.Entry.class);
    assertEquals("java.util", entry.packageName());
    assertEquals(java.util.List.of("Map", "Entry"), entry.simpleNames());
  }

  @Test
  void rejectsInvalidIdentifiers() {
    assertThrows(IllegalArgumentException.class, () -> Forgery.class_("Hello World"));
    assertThrows(IllegalArgumentException.class, () -> Forgery.file("com.example;evil", src -> {
    }));
    assertThrows(IllegalArgumentException.class, () -> Expr.lit("x").field("foo; bar"));
    assertThrows(IllegalArgumentException.class, () -> new MethodRefExpr(null, null, "size"));
  }

  @Test
  void ifChainFreezesIntoIfStmt() {
    final TypeDecl decl = Forgery.class_("Flow")
      .method("run", m -> m.body(b -> {
        b.if_(b.param("n").lt(Expr.lit(0)), then -> then.return_(Expr.lit(0)))
          .else_(els -> els.return_(b.param("n")));
      }))
      .build();

    assertInstanceOf(IfStmt.class, decl.methods().getFirst().body().getFirst());
    final IfStmt ifStmt = (IfStmt) decl.methods().getFirst().body().getFirst();
    assertEquals(1, ifStmt.elseBranch().size());
  }

  @Test
  void sourceFileToStringDoesNotRender() {
    final SourceFile file = Forgery.file("com.example", src -> src.class_("Hello", c -> {
    }));
    assertEquals("SourceFile[com.example]", file.toString());
  }
}
