package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.stmt.Block;
import io.iridium4j.forgery.stmt.ExprStmt;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TemplateExprTest {

  @Test
  void parsesAllSupportedPlaceholdersAndEscapedDollar() {
    final LocalExpr local = new LocalExpr("target", TypeRef.STRING);
    final ParamExpr param = new ParamExpr("value", TypeRef.INT);
    final Expr expr = Expr.template(
      "$$prefix $T.$N($S, $N, $L, $L, $L, $L, $L)",
      List.class,
      "of",
      "hello",
      local,
      param,
      42L,
      true,
      'x',
      "rawToken"
    );

    final TemplateExpr template = assertInstanceOf(TemplateExpr.class, expr);
    assertEquals(19, template.parts().size());
    assertEquals(new TemplateExpr.Text("$prefix "), template.parts().get(0));
    assertEquals(new TemplateExpr.TypeArg(TypeRef.of(List.class)), template.parts().get(1));
    assertEquals(new TemplateExpr.NameArg("of"), template.parts().get(3));
    assertEquals(new TemplateExpr.StringArg("hello"), template.parts().get(5));
    assertEquals(new TemplateExpr.NameArg("target"), template.parts().get(7));
    assertEquals(new TemplateExpr.ExprArg(param), template.parts().get(9));
    assertEquals(new TemplateExpr.ScalarArg(42L), template.parts().get(11));
    assertEquals(new TemplateExpr.ScalarArg(true), template.parts().get(13));
    assertEquals(new TemplateExpr.ScalarArg('x'), template.parts().get(15));
    assertEquals(new TemplateExpr.RawArg("rawToken"), template.parts().get(17));
  }

  @Test
  void allowsNullForStringPlaceholderAndParamExprForNamePlaceholder() {
    final ParamExpr param = new ParamExpr("arg", TypeRef.OBJECT);
    final TemplateExpr template = assertInstanceOf(
      TemplateExpr.class,
      Expr.template("$N($S)", param, null)
    );

    assertEquals(new TemplateExpr.NameArg("arg"), template.parts().get(0));
    final TemplateExpr.StringArg stringArg = assertInstanceOf(TemplateExpr.StringArg.class, template.parts().get(2));
    assertNull(stringArg.value());
  }

  @Test
  void blockTemplateAppendsExprStmt() {
    final Block block = new Block();
    block.template("$T.check($S)", List.class, "ok");

    assertEquals(1, block.statements().size());
    final ExprStmt stmt = assertInstanceOf(ExprStmt.class, block.statements().getFirst());
    assertInstanceOf(TemplateExpr.class, stmt.expression());
  }

  @Test
  void rejectsMalformedPlaceholdersAndMismatchedArguments() {
    assertThrows(IllegalArgumentException.class, () -> Expr.template(null));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("foo$", "a"));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$Z", "a"));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$T $S", List.class));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$T", List.class, "extra"));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$T", "not-a-type"));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$T", (Object) null));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$S", 123));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$N", "class"));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$N", 123));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$L", new Object()));
    assertThrows(IllegalArgumentException.class, () -> Expr.template("$L", (Object) null));

    final IllegalArgumentException error = assertThrows(
      IllegalArgumentException.class,
      () -> Expr.template("call($T)", 42)
    );
    assertTrue(error.getMessage().contains("$T"));
  }
}
