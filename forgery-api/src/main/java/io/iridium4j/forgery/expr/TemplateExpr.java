package io.iridium4j.forgery.expr;

import io.iridium4j.forgery.model.Names;
import io.iridium4j.forgery.model.TypeRef;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A parameterized code template expression supporting typed placeholders.
 *
 * <p>Supported placeholders:
 * <ul>
 *   <li>{@code $$} — literal {@code $} character</li>
 *   <li>{@code $T} — type reference ({@link TypeRef} or {@link Class}), auto-imported by backends</li>
 *   <li>{@code $S} — string literal ({@link String} or {@code null}), escaped or rendered as {@code null}</li>
 *   <li>{@code $N} — Java identifier ({@link String}, {@link LocalExpr}, or {@link ParamExpr})</li>
 *   <li>{@code $L} — expression or literal ({@link Expr}, {@link Number}, {@link Boolean}, {@link Character}, or raw {@link String} token)</li>
 * </ul>
 *
 * @param format the original template format string
 * @param parts  the parsed, validated template segments
 */
public record TemplateExpr(String format, List<Part> parts) implements Expr {

  /** Canonical constructor; validates non-null format and defensively copies parts. */
  public TemplateExpr {
    Objects.requireNonNull(format, "format");
    Objects.requireNonNull(parts, "parts");
    parts = List.copyOf(parts);
  }

  /**
   * Parses and validates a template format string and its positional arguments.
   *
   * @param format the template format string
   * @param args   positional placeholder arguments
   * @return a validated {@link TemplateExpr}
   * @throws IllegalArgumentException if the format string has invalid placeholders,
   *     an argument count mismatch occurs, or an argument type does not match its placeholder
   */
  public static TemplateExpr of(final String format, final Object... args) {
    if (format == null) {
      throw new IllegalArgumentException("Template format must not be null");
    }
    if (args == null) {
      throw new IllegalArgumentException("Template arguments must not be null");
    }

    final List<Part> parsed = new ArrayList<>();
    final StringBuilder text = new StringBuilder();
    int argIndex = 0;

    for (int i = 0; i < format.length(); i++) {
      final char ch = format.charAt(i);
      if (ch != '$') {
        text.append(ch);
        continue;
      }
      if (i + 1 >= format.length()) {
        throw new IllegalArgumentException("Trailing '$' at end of template: " + format);
      }

      final char spec = format.charAt(++i);
      if (spec == '$') {
        text.append('$');
        continue;
      }

      if (!text.isEmpty()) {
        parsed.add(new Text(text.toString()));
        text.setLength(0);
      }

      if (argIndex >= args.length) {
        throw new IllegalArgumentException(
          "Missing argument for placeholder $" + spec + " at index " + argIndex + " in template: " + format
        );
      }

      final Object arg = args[argIndex++];
      parsed.add(parseArgument(spec, arg, argIndex - 1, format));
    }

    if (!text.isEmpty()) {
      parsed.add(new Text(text.toString()));
    }

    if (argIndex != args.length) {
      throw new IllegalArgumentException(
        "Expected " + argIndex + " template argument(s) but got " + args.length + " for template: " + format
      );
    }

    return new TemplateExpr(format, parsed);
  }

  private static Part parseArgument(
    final char spec,
    final Object arg,
    final int index,
    final String format
  ) {
    return switch (spec) {
      case 'T' -> parseType(arg, index, format);
      case 'S' -> parseString(arg, index, format);
      case 'N' -> parseName(arg, index, format);
      case 'L' -> parseLiteral(arg, index, format);
      default -> throw new IllegalArgumentException(
        "Unknown placeholder '$" + spec + "' in template: " + format
      );
    };
  }

  private static Part parseType(final Object arg, final int index, final String format) {
    if (arg instanceof final TypeRef typeRef) {
      return new TypeArg(typeRef);
    }
    if (arg instanceof final Class<?> clazz) {
      return new TypeArg(TypeRef.of(clazz));
    }
    throw new IllegalArgumentException(
      "Placeholder $T at index " + index + " requires TypeRef or Class<?>, got " + describe(arg) + " in template: " + format
    );
  }

  private static Part parseString(final Object arg, final int index, final String format) {
    if (arg == null) {
      return new StringArg(null);
    }
    if (arg instanceof final String value) {
      return new StringArg(value);
    }
    throw new IllegalArgumentException(
      "Placeholder $S at index " + index + " requires String or null, got " + describe(arg) + " in template: " + format
    );
  }

  private static Part parseName(final Object arg, final int index, final String format) {
    if (arg instanceof final String name) {
      return new NameArg(Names.requireIdentifier(name));
    }
    if (arg instanceof final LocalExpr local) {
      return new NameArg(local.name());
    }
    if (arg instanceof final ParamExpr param) {
      return new NameArg(param.name());
    }
    throw new IllegalArgumentException(
      "Placeholder $N at index " + index + " requires String, LocalExpr, or ParamExpr, got " + describe(arg) + " in template: " + format
    );
  }

  private static Part parseLiteral(final Object arg, final int index, final String format) {
    if (arg instanceof final Expr expr) {
      return new ExprArg(expr);
    }
    if (arg instanceof Number || arg instanceof Boolean || arg instanceof Character) {
      return new ScalarArg(arg);
    }
    if (arg instanceof final String raw) {
      return new RawArg(raw);
    }
    throw new IllegalArgumentException(
      "Placeholder $L at index " + index + " requires Expr, Number, Boolean, Character, or String, got "
        + describe(arg) + " in template: " + format
    );
  }

  private static String describe(final Object arg) {
    return arg == null ? "null" : arg.getClass().getName();
  }

  /**
   * A parsed segment of a {@link TemplateExpr}.
   */
  public sealed interface Part permits Text, TypeArg, StringArg, NameArg, ExprArg, ScalarArg, RawArg {
  }

  /** Verbatim text segment (with {@code $$} already unescaped to {@code $}). */
  public record Text(String value) implements Part {
    public Text {
      Objects.requireNonNull(value, "value");
    }
  }

  /** Type placeholder ({@code $T}) segment. */
  public record TypeArg(TypeRef type) implements Part {
    public TypeArg {
      Objects.requireNonNull(type, "type");
    }
  }

  /** String literal placeholder ({@code $S}) segment; {@code value} may be {@code null}. */
  public record StringArg(String value) implements Part {
  }

  /** Identifier placeholder ({@code $N}) segment. */
  public record NameArg(String name) implements Part {
    public NameArg {
      name = Names.requireIdentifier(name);
    }
  }

  /** Nested expression placeholder ({@code $L}) segment. */
  public record ExprArg(Expr expr) implements Part {
    public ExprArg {
      Objects.requireNonNull(expr, "expr");
    }
  }

  /** Scalar literal placeholder ({@code $L}) segment ({@link Number}, {@link Boolean}, or {@link Character}). */
  public record ScalarArg(Object value) implements Part {
    public ScalarArg {
      Objects.requireNonNull(value, "value");
    }
  }

  /** Raw token placeholder ({@code $L}) segment from a {@link String}. */
  public record RawArg(String token) implements Part {
    public RawArg {
      Objects.requireNonNull(token, "token");
    }
  }
}
