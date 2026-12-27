package io.iridium4j.forgery;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.ClassRef;
import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVar;
import io.iridium4j.forgery.model.TypeVarRef;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NamesTest {

  private static final List<String> CONTEXTUAL_KEYWORDS = List.of(
    "record", "when", "sealed", "permits", "var", "yield"
  );

  private static final List<String> RESTRICTED_TYPE_NAMES = List.of(
    "record", "sealed", "permits", "var", "yield"
  );

  private static final List<String> RESERVED_KEYWORDS = List.of(
    "class", "return", "_", "true", "false", "null"
  );

  @Test
  void acceptsContextualKeywordsInPackageNames() {
    final String pkg = "com.acme.record.when.sealed.permits.var.yield";
    assertEquals(pkg, Names.requirePackage(pkg));

    final SourceFile file = Forgery.file(pkg, src -> src.class_("Sample", c -> c.public_()));
    assertEquals(pkg, file.packageName());

    final ClassRef classRef = ClassRef.of(pkg + ".Sample");
    assertEquals(pkg, classRef.packageName());
    assertEquals(List.of("Sample"), classRef.simpleNames());
  }

  @Test
  void acceptsContextualKeywordsInFieldParameterAndMethodNames() {
    for (final String keyword : CONTEXTUAL_KEYWORDS) {
      assertEquals(keyword, Names.requireIdentifier(keyword));

      final TypeDecl decl = Forgery.class_("Holder")
        .field(String.class, keyword)
        .method(keyword, m -> {
          m.parameter(String.class, keyword);
          m.body(b -> b.local(keyword, Expr.lit("v")));
        })
        .build();

      assertEquals(keyword, decl.fields().getFirst().name());
      assertEquals(keyword, decl.methods().getFirst().name());
      assertEquals(keyword, decl.methods().getFirst().parameters().getFirst().name());
    }
  }

  @Test
  void acceptsWhenAsTypeIdentifier() {
    assertEquals("when", Names.requireTypeIdentifier("when"));
    assertEquals("when", Forgery.class_("when").build().name());
    assertEquals("when", TypeVar.of("when").name());
    assertEquals("when", ((TypeVarRef) TypeRef.typeVar("when")).name());

    final ClassRef topLevel = ClassRef.of("com.acme.when");
    assertEquals("com.acme", topLevel.packageName());
    assertEquals(List.of("when"), topLevel.simpleNames());

    final ClassRef nested = ClassRef.of("com.acme.Outer").nested("when");
    assertEquals(List.of("Outer", "when"), nested.simpleNames());
  }

  @Test
  void rejectsRestrictedTypeIdentifiersAsTypes() {
    for (final String restricted : RESTRICTED_TYPE_NAMES) {
      assertThrows(IllegalArgumentException.class, () -> Names.requireTypeIdentifier(restricted));
      assertThrows(IllegalArgumentException.class, () -> Forgery.class_(restricted));
      assertThrows(IllegalArgumentException.class, () -> new TypeDecl(
        TypeKind.CLASS,
        restricted,
        Set.of(),
        List.of(),
        Optional.empty(),
        List.of(),
        Optional.empty(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of(),
        List.of()
      ));
      assertThrows(IllegalArgumentException.class, () -> TypeVar.of(restricted));
      assertThrows(IllegalArgumentException.class, () -> TypeRef.typeVar(restricted));
      assertThrows(IllegalArgumentException.class, () -> new TypeVarRef(restricted, List.of()));
      assertThrows(IllegalArgumentException.class, () -> ClassRef.of("com.acme." + restricted));
      assertThrows(IllegalArgumentException.class, () -> new ClassRef("com.acme", List.of(restricted)));
      assertThrows(IllegalArgumentException.class, () -> ClassRef.of("com.acme.Outer").nested(restricted));
    }
  }

  @Test
  void rejectsReservedKeywordsEverywhere() {
    for (final String reserved : RESERVED_KEYWORDS) {
      assertThrows(IllegalArgumentException.class, () -> Names.requireIdentifier(reserved));
      assertThrows(IllegalArgumentException.class, () -> Names.requireTypeIdentifier(reserved));
      assertThrows(IllegalArgumentException.class, () -> Names.requirePackage("com.acme." + reserved));
      assertThrows(IllegalArgumentException.class, () -> Forgery.class_(reserved));
      assertThrows(IllegalArgumentException.class, () -> Forgery.class_("Holder").field(String.class, reserved));
      assertThrows(IllegalArgumentException.class, () -> Forgery.class_("Holder").method(reserved, m -> {
      }));
      assertThrows(IllegalArgumentException.class, () -> Forgery.class_("Holder").method("m", m -> {
        m.parameter(String.class, reserved);
      }));
      assertThrows(IllegalArgumentException.class, () -> TypeVar.of(reserved));
      assertThrows(IllegalArgumentException.class, () -> ClassRef.of("com.acme." + reserved));
    }
  }
}
