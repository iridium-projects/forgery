package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.SwitchExpr;
import io.iridium4j.forgery.stmt.AssignStmt;
import io.iridium4j.forgery.stmt.BlockStmt;
import io.iridium4j.forgery.stmt.BreakStmt;
import io.iridium4j.forgery.stmt.ContinueStmt;
import io.iridium4j.forgery.stmt.DoWhileStmt;
import io.iridium4j.forgery.stmt.ExprStmt;
import io.iridium4j.forgery.stmt.ForEachStmt;
import io.iridium4j.forgery.stmt.ForStmt;
import io.iridium4j.forgery.stmt.IfStmt;
import io.iridium4j.forgery.stmt.LocalDeclStmt;
import io.iridium4j.forgery.stmt.ReturnStmt;
import io.iridium4j.forgery.stmt.Stmt;
import io.iridium4j.forgery.stmt.Stmts;
import io.iridium4j.forgery.stmt.SuperCallStmt;
import io.iridium4j.forgery.stmt.SwitchCase;
import io.iridium4j.forgery.stmt.SwitchStmt;
import io.iridium4j.forgery.stmt.SynchronizedStmt;
import io.iridium4j.forgery.stmt.ThisCallStmt;
import io.iridium4j.forgery.stmt.ThrowStmt;
import io.iridium4j.forgery.stmt.TryStmt;
import io.iridium4j.forgery.stmt.WhileStmt;
import com.io7m.jodist.CodeBlock;

import java.util.List;

/**
 * Renders statement models as Jodist code blocks.
 */
public final class StmtRenderer {

  private StmtRenderer() {
  }

  /**
   * Renders a statement to a Jodist code block.
   *
   * @param stmt the statement to render
   * @return the rendered code block
   */
  public static CodeBlock render(final Stmt stmt) {
    final Stmt frozen = Stmts.freeze(stmt);
    return switch (frozen) {
      case ExprStmt exprStmt -> statement(ExprRenderer.render(exprStmt.expression()));
      case ReturnStmt returnStmt -> returnStmt(returnStmt);
      case ThrowStmt throwStmt -> statement(CodeBlock.of("throw $L", ExprRenderer.render(throwStmt.value())));
      case AssignStmt assign -> statement(CodeBlock.of(
        "$L = $L",
        ExprRenderer.render(assign.target()),
        ExprRenderer.render(assign.value())
      ));

      case LocalDeclStmt local -> local(local);
      case IfStmt ifStmt -> ifStmt(ifStmt);
      case WhileStmt whileStmt -> whileStmt(whileStmt);
      case DoWhileStmt doWhile -> doWhile(doWhile);
      case ForStmt forStmt -> forStmt(forStmt);
      case ForEachStmt forEach -> forEach(forEach);
      case SwitchStmt switchStmt -> switchStmt(switchStmt);
      case TryStmt tryStmt -> tryStmt(tryStmt);
      case SynchronizedStmt synchronizedStmt -> synchronizedStmt(synchronizedStmt);
      case BreakStmt breakStmt -> breakStmt(breakStmt);
      case ContinueStmt continueStmt -> continueStmt(continueStmt);
      case SuperCallStmt superCall -> statement(call("super", superCall.arguments()));
      case ThisCallStmt thisCall -> statement(call("this", thisCall.arguments()));
      case BlockStmt blockStmt -> block(blockStmt.statements());
    };
  }

  /**
   * Renders a switch expression to a Jodist code block.
   *
   * @param switchExpr the switch expression to render
   * @return the rendered code block
   */
  static CodeBlock switchExpr(final SwitchExpr switchExpr) {
    final CodeBlock.Builder builder = CodeBlock.builder()
      .add("switch ($L) {\n", ExprRenderer.render(switchExpr.selector()))
      .indent();

    for (final SwitchCase switchCase : switchExpr.cases()) {
      builder.add(switchCase(switchCase, true));
    }

    return builder.unindent().add("}").build();
  }

  private static CodeBlock statement(final CodeBlock code) {
    return CodeBlock.builder().addStatement("$L", code).build();
  }

  private static CodeBlock returnStmt(final ReturnStmt returnStmt) {
    if (returnStmt.value() == null) {
      return CodeBlock.builder().addStatement("return").build();
    }

    return statement(CodeBlock.of("return $L", ExprRenderer.render(returnStmt.value())));
  }

  private static CodeBlock local(final LocalDeclStmt local) {
    if (local.initializer() == null) {
      if (local.inferred()) {
        throw new IllegalStateException("inferred local requires initializer: " + local.name());
      }

      return CodeBlock.builder().addStatement("$T $L", TypeNames.of(local.type()), local.name()).build();
    }

    if (local.inferred()) {
      return CodeBlock.builder()
        .addStatement("var $L = $L", local.name(), ExprRenderer.render(local.initializer()))
        .build();
    }

    return CodeBlock.builder()
      .addStatement("$T $L = $L", TypeNames.of(local.type()), local.name(), ExprRenderer.render(local.initializer()))
      .build();
  }

  private static CodeBlock ifStmt(final IfStmt ifStmt) {
    final CodeBlock.Builder builder = CodeBlock.builder()
      .beginControlFlow("if ($L)", ExprRenderer.render(ifStmt.condition()));

    addAll(builder, ifStmt.thenBranch());
    for (final IfStmt.ElseIf elseIf : ifStmt.elseIfs()) {
      builder.nextControlFlow("else if ($L)", ExprRenderer.render(elseIf.condition()));
      addAll(builder, elseIf.body());
    }

    if (!ifStmt.elseBranch().isEmpty()) {
      builder.nextControlFlow("else");
      addAll(builder, ifStmt.elseBranch());
    }

    return builder.endControlFlow().build();
  }

  private static CodeBlock whileStmt(final WhileStmt whileStmt) {
    final CodeBlock.Builder builder = CodeBlock.builder()
      .beginControlFlow("while ($L)", ExprRenderer.render(whileStmt.condition()));
    addAll(builder, whileStmt.body());

    return builder.endControlFlow().build();
  }

  private static CodeBlock doWhile(final DoWhileStmt doWhile) {
    final CodeBlock.Builder builder = CodeBlock.builder().beginControlFlow("do");
    addAll(builder, doWhile.body());

    return builder.endControlFlow("while ($L)", ExprRenderer.render(doWhile.condition())).build();
  }

  private static CodeBlock forStmt(final ForStmt forStmt) {
    final CodeBlock.Builder header = CodeBlock.builder().add("for (");
    header.add(inlineStmts(forStmt.init()));
    header.add("; ");

    if (forStmt.condition() != null) {
      header.add(ExprRenderer.render(forStmt.condition()));
    }

    header.add("; ");
    header.add(inlineStmts(forStmt.update()));
    header.add(")");

    final CodeBlock.Builder builder = CodeBlock.builder().beginControlFlow("$L", header.build());
    addAll(builder, forStmt.body());

    return builder.endControlFlow().build();
  }

  private static CodeBlock forEach(final ForEachStmt forEach) {
    final CodeBlock.Builder builder = CodeBlock.builder().beginControlFlow(
      "for ($T $L : $L)",
      TypeNames.of(forEach.type()),
      forEach.name(),
      ExprRenderer.render(forEach.iterable())
    );
    addAll(builder, forEach.body());
    return builder.endControlFlow().build();
  }

  private static CodeBlock switchStmt(final SwitchStmt switchStmt) {
    final CodeBlock.Builder builder = CodeBlock.builder()
      .beginControlFlow("switch ($L)", ExprRenderer.render(switchStmt.selector()));
    for (final SwitchCase switchCase : switchStmt.cases()) {
      builder.add(switchCase(switchCase, false));
    }
    return builder.endControlFlow().build();
  }

  private static CodeBlock switchCase(final SwitchCase switchCase, final boolean expression) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    builder.add(caseLabel(switchCase));
    builder.add(" -> ");
    if (switchCase.yieldValue() != null) {
      builder.add("$L;\n", ExprRenderer.render(switchCase.yieldValue()));
      return builder.build();
    }
    if (switchCase.body().size() == 1 && !expression) {
      builder.add(render(switchCase.body().getFirst()));
      return builder.build();
    }
    builder.add("{\n").indent();
    addAll(builder, switchCase.body());
    return builder.unindent().add("}\n").build();
  }

  private static CodeBlock caseLabel(final SwitchCase switchCase) {
    if (switchCase.defaultCase()) {
      return CodeBlock.of("default");
    }
    if (switchCase.patternType() != null) {
      final CodeBlock.Builder builder = CodeBlock.builder()
        .add("case $T $L", TypeNames.of(switchCase.patternType()), switchCase.patternName());
      if (switchCase.guard() != null) {
        builder.add(" when $L", ExprRenderer.render(switchCase.guard()));
      }
      return builder.build();
    }
    final CodeBlock.Builder builder = CodeBlock.builder().add("case ");
    for (int i = 0; i < switchCase.labels().size(); i++) {
      if (i > 0) {
        builder.add(", ");
      }
      builder.add(ExprRenderer.render(switchCase.labels().get(i)));
    }
    return builder.build();
  }

  private static CodeBlock tryStmt(final TryStmt tryStmt) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    if (tryStmt.resources().isEmpty()) {
      builder.beginControlFlow("try");
    } else {
      builder.beginControlFlow("try ($L)", resources(tryStmt.resources()));
    }
    addAll(builder, tryStmt.body());
    for (final TryStmt.CatchClause clause : tryStmt.catches()) {
      builder.nextControlFlow("catch ($T $L)", TypeNames.of(clause.type()), clause.name());
      addAll(builder, clause.body());
    }
    if (!tryStmt.finallyBody().isEmpty()) {
      builder.nextControlFlow("finally");
      addAll(builder, tryStmt.finallyBody());
    }
    return builder.endControlFlow().build();
  }

  private static CodeBlock resources(final List<TryStmt.Resource> resources) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    for (int i = 0; i < resources.size(); i++) {
      if (i > 0) {
        builder.add("; ");
      }
      final TryStmt.Resource resource = resources.get(i);
      builder.add(
        "$T $L = $L",
        TypeNames.of(resource.type()),
        resource.name(),
        ExprRenderer.render(resource.initializer())
      );
    }
    return builder.build();
  }

  private static CodeBlock synchronizedStmt(final SynchronizedStmt synchronizedStmt) {
    final CodeBlock.Builder builder = CodeBlock.builder()
      .beginControlFlow("synchronized ($L)", ExprRenderer.render(synchronizedStmt.monitor()));
    addAll(builder, synchronizedStmt.body());
    return builder.endControlFlow().build();
  }

  private static CodeBlock breakStmt(final BreakStmt breakStmt) {
    if (breakStmt.label() == null) {
      return CodeBlock.builder().addStatement("break").build();
    }
    return CodeBlock.builder().addStatement("break $L", breakStmt.label()).build();
  }

  private static CodeBlock continueStmt(final ContinueStmt continueStmt) {
    if (continueStmt.label() == null) {
      return CodeBlock.builder().addStatement("continue").build();
    }
    return CodeBlock.builder().addStatement("continue $L", continueStmt.label()).build();
  }

  private static CodeBlock call(final String name, final List<Expr> arguments) {
    final CodeBlock.Builder builder = CodeBlock.builder().add("$L(", name);
    ExprRenderer.args(builder, arguments);
    return builder.add(")").build();
  }

  private static CodeBlock block(final List<Stmt> statements) {
    final CodeBlock.Builder builder = CodeBlock.builder().beginControlFlow("");
    addAll(builder, statements);
    return builder.endControlFlow().build();
  }

  private static void addAll(final CodeBlock.Builder builder, final List<Stmt> statements) {
    for (final Stmt stmt : statements) {
      builder.add(render(stmt));
    }
  }

  private static CodeBlock inlineStmts(final List<Stmt> statements) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    for (int i = 0; i < statements.size(); i++) {
      if (i > 0) {
        builder.add(", ");
      }
      builder.add(inline(statements.get(i)));
    }
    return builder.build();
  }

  private static CodeBlock inline(final Stmt stmt) {
    final Stmt frozen = Stmts.freeze(stmt);
    return switch (frozen) {
      case AssignStmt assign -> CodeBlock.of(
        "$L = $L",
        ExprRenderer.render(assign.target()),
        ExprRenderer.render(assign.value())
      );
      case LocalDeclStmt local -> {
        if (local.inferred()) {
          yield CodeBlock.of("var $L = $L", local.name(), ExprRenderer.render(local.initializer()));
        }
        yield CodeBlock.of(
          "$T $L = $L",
          TypeNames.of(local.type()),
          local.name(),
          ExprRenderer.render(local.initializer())
        );
      }
      case ExprStmt exprStmt -> ExprRenderer.render(exprStmt.expression());
      default -> throw new IllegalStateException("cannot inline statement in for-header: " + frozen);
    };
  }
}
