package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.expr.ArrayGetExpr;
import io.iridium4j.forgery.expr.BinaryExpr;
import io.iridium4j.forgery.expr.CastExpr;
import io.iridium4j.forgery.expr.ClassLitExpr;
import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.expr.FieldExpr;
import io.iridium4j.forgery.expr.InstanceOfExpr;
import io.iridium4j.forgery.expr.InvokeExpr;
import io.iridium4j.forgery.expr.InvokeStaticExpr;
import io.iridium4j.forgery.expr.LambdaExpr;
import io.iridium4j.forgery.expr.LiteralExpr;
import io.iridium4j.forgery.expr.LocalExpr;
import io.iridium4j.forgery.expr.MethodRefExpr;
import io.iridium4j.forgery.expr.NewArrayExpr;
import io.iridium4j.forgery.expr.NewExpr;
import io.iridium4j.forgery.expr.NullExpr;
import io.iridium4j.forgery.expr.ParamExpr;
import io.iridium4j.forgery.expr.StaticFieldExpr;
import io.iridium4j.forgery.expr.StringConcatExpr;
import io.iridium4j.forgery.expr.SuperExpr;
import io.iridium4j.forgery.expr.SwitchExpr;
import io.iridium4j.forgery.expr.TemplateExpr;
import io.iridium4j.forgery.expr.TernaryExpr;
import io.iridium4j.forgery.expr.ThisExpr;
import io.iridium4j.forgery.expr.UnaryExpr;
import io.iridium4j.forgery.stmt.Stmt;
import com.io7m.jodist.CodeBlock;

import java.util.List;

/**
 * Renders expression models as Jodist code blocks.
 */
public final class ExprRenderer {

  private ExprRenderer() {
  }

  /**
   * Renders an expression to a Jodist code block.
   *
   * @param expr the expression to render
   * @return the rendered code block
   */
  public static CodeBlock render(final Expr expr) {
    return switch (expr) {
      case LiteralExpr literal -> literal(literal);
      case NullExpr _ -> CodeBlock.of("null");
      case ThisExpr _ -> CodeBlock.of("this");
      case SuperExpr _ -> CodeBlock.of("super");
      case ClassLitExpr classLit -> CodeBlock.of("$T.class", TypeNames.of(classLit.type()));
      case FieldExpr field -> CodeBlock.of("$L.$L", render(field.receiver()), field.name());
      case StaticFieldExpr field -> CodeBlock.of("$T.$L", TypeNames.of(field.owner()), field.name());
      case ArrayGetExpr arrayGet -> CodeBlock.of("$L[$L]", render(arrayGet.array()), render(arrayGet.index()));
      case InvokeExpr invoke -> call(render(invoke.receiver()), invoke.name(), invoke.arguments());
      case InvokeStaticExpr invoke -> call(CodeBlock.of("$T", TypeNames.of(invoke.owner())), invoke.name(), invoke.arguments());
      case NewExpr newExpr -> {
        final CodeBlock.Builder builder = CodeBlock.builder().add("new $T(", TypeNames.of(newExpr.type()));
        args(builder, newExpr.arguments());
        yield builder.add(")").build();
      }

      case NewArrayExpr newArray -> newArray(newArray);
      case CastExpr cast -> CodeBlock.of("($T) $L", TypeNames.of(cast.type()), render(cast.value()));
      case InstanceOfExpr instanceOf -> instanceOf(instanceOf);
      case LambdaExpr lambda -> lambda(lambda);
      case MethodRefExpr methodRef -> methodRef(methodRef);
      case SwitchExpr switchExpr -> StmtRenderer.switchExpr(switchExpr);
      case TernaryExpr ternary -> CodeBlock.of("($L ? $L : $L)", render(ternary.condition()), render(ternary.thenExpr()), render(ternary.elseExpr()));
      case BinaryExpr binary -> CodeBlock.of("($L $L $L)", render(binary.left()), binary.op().symbol(), render(binary.right()));
      case UnaryExpr unary -> CodeBlock.of("($L$L)", unary.op().symbol(), render(unary.operand()));
      case LocalExpr local -> CodeBlock.of("$L", local.name());
      case ParamExpr param -> CodeBlock.of("$L", param.name());
      case StringConcatExpr concat -> CodeBlock.of("($L + $L)", render(concat.left()), render(concat.right()));
      case TemplateExpr template -> template(template);
    };
  }

  private static CodeBlock template(final TemplateExpr template) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    for (final TemplateExpr.Part part : template.parts()) {
      switch (part) {
        case TemplateExpr.Text text -> builder.add("$L", text.value());
        case TemplateExpr.TypeArg typeArg -> builder.add("$T", TypeNames.of(typeArg.type()));
        case TemplateExpr.StringArg stringArg -> {
          if (stringArg.value() == null) {
            builder.add("null");
          } else {
            builder.add(Literals.of(stringArg.value()));
          }
        }
        case TemplateExpr.NameArg nameArg -> builder.add("$L", nameArg.name());
        case TemplateExpr.ExprArg exprArg -> builder.add(render(exprArg.expr()));
        case TemplateExpr.ScalarArg scalarArg -> builder.add(Literals.of(scalarArg.value()));
        case TemplateExpr.RawArg rawArg -> builder.add("$L", rawArg.token());
      }
    }
    return builder.build();
  }

  private static CodeBlock literal(final LiteralExpr literal) {
    final Object value = literal.value();
    if (literal.textBlock() && value instanceof String text) {
      return Literals.textBlock(text);
    }
    return Literals.of(value);
  }

  private static CodeBlock call(final CodeBlock target, final String name, final List<Expr> arguments) {
    final CodeBlock.Builder builder = CodeBlock.builder().add("$L.$L(", target, name);
    args(builder, arguments);

    return builder.add(")").build();
  }

  /**
   * Appends a comma-separated sequence of rendered argument expressions to the given builder.
   *
   * @param builder   the target code block builder
   * @param arguments the argument expressions to render
   */
  static void args(final CodeBlock.Builder builder, final List<Expr> arguments) {
    for (int i = 0; i < arguments.size(); i++) {
      if (i > 0) {
        builder.add(", ");
      }

      builder.add(render(arguments.get(i)));
    }
  }

  private static CodeBlock newArray(final NewArrayExpr newArray) {
    if (newArray.size() != null) {
      return CodeBlock.of("new $T[$L]", TypeNames.of(newArray.component()), render(newArray.size()));
    }

    final CodeBlock.Builder builder = CodeBlock.builder().add("new $T[] {", TypeNames.of(newArray.component()));
    args(builder, newArray.values());

    return builder.add("}").build();
  }

  private static CodeBlock instanceOf(final InstanceOfExpr instanceOf) {
    if (instanceOf.binding() == null) {
      return CodeBlock.of("($L instanceof $T)", render(instanceOf.value()), TypeNames.of(instanceOf.type()));
    }

    return CodeBlock.of(
      "($L instanceof $T $L)",
      render(instanceOf.value()),
      TypeNames.of(instanceOf.type()),
      instanceOf.binding()
    );
  }

  private static CodeBlock lambda(final LambdaExpr lambda) {
    final CodeBlock.Builder builder = CodeBlock.builder();
    if (lambda.parameters().size() == 1) {
      builder.add("$L -> ", lambda.parameters().getFirst());
    } else {
      builder.add("(");

      for (int i = 0; i < lambda.parameters().size(); i++) {
        if (i > 0) {
          builder.add(", ");
        }

        builder.add("$L", lambda.parameters().get(i));
      }

      builder.add(") -> ");
    }
    if (lambda.expressionBody() != null) {
      return builder.add(render(lambda.expressionBody())).build();
    }

    builder.add("{\n").indent();

    for (final Stmt stmt : lambda.blockBody()) {
      builder.add(StmtRenderer.render(stmt));
    }

    return builder.unindent().add("}").build();
  }

  private static CodeBlock methodRef(final MethodRefExpr methodRef) {
    if (methodRef.receiver() != null) {
      return CodeBlock.of("$L::$L", render(methodRef.receiver()), methodRef.name());
    }

    return CodeBlock.of("$T::$L", TypeNames.of(methodRef.owner()), methodRef.name());
  }
}
