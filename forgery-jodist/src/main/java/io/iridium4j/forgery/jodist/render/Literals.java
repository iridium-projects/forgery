package io.iridium4j.forgery.jodist.render;

import com.io7m.jodist.CodeBlock;

/**
 * Renders literal values as Jodist code blocks, including escaping for
 * characters, strings and text blocks.
 */
final class Literals {

  private Literals() {
  }

  /**
   * Renders a literal value as a Jodist code block.
   *
   * @param value the literal value
   * @return the rendered code block
   */
  static CodeBlock of(final Object value) {
    if (value instanceof String string) {
      return CodeBlock.of("$S", string);
    }

    if (value instanceof Character character) {
      return CodeBlock.of("'$L'", escapeChar(character));
    }

    if (value instanceof Float number) {
      if (number.isNaN()) {
        return CodeBlock.of("$T.NaN", Float.class);
      }
      if (number.isInfinite()) {
        return CodeBlock.of(number > 0 ? "$T.POSITIVE_INFINITY" : "$T.NEGATIVE_INFINITY", Float.class);
      }
      return CodeBlock.of("$Lf", number);
    }

    if (value instanceof Double number) {
      if (number.isNaN()) {
        return CodeBlock.of("$T.NaN", Double.class);
      }
      if (number.isInfinite()) {
        return CodeBlock.of(number > 0 ? "$T.POSITIVE_INFINITY" : "$T.NEGATIVE_INFINITY", Double.class);
      }
      return CodeBlock.of("$L", number);
    }

    if (value instanceof Long) {
      return CodeBlock.of("$LL", value);
    }

    return CodeBlock.of("$L", value);
  }

  /**
   * Renders a text block with its content escaped.
   *
   * @param text the text block content
   * @return the rendered code block
   */
  static CodeBlock textBlock(final String text) {
    return CodeBlock.of("\"\"\"\n$L\"\"\"", escapeTextBlock(text));
  }

  private static String escapeChar(final char value) {
    return switch (value) {
      case '\b' -> "\\b";
      case '\t' -> "\\t";
      case '\n' -> "\\n";
      case '\f' -> "\\f";
      case '\r' -> "\\r";
      case '\'' -> "\\'";
      case '\\' -> "\\\\";
      default -> {
        if (value < 0x20 || value == 0x7f) {
          yield String.format("\\u%04x", (int) value);
        }
        yield String.valueOf(value);
      }
    };
  }

  private static String escapeTextBlock(final String text) {
    final int len = text.length();
    final StringBuilder out = new StringBuilder(len);

    for (int i = 0; i < len; i++) {
      final char ch = text.charAt(i);
      switch (ch) {
        case '\\' -> out.append("\\\\");
        case '\r' -> out.append("\\r");
        case '\t' -> out.append("\\t");
        case '\b' -> out.append("\\b");
        case '\f' -> out.append("\\f");
        case '\n' -> out.append('\n');
        case '"' -> {
          final char next1 = i + 1 < len ? text.charAt(i + 1) : '"';
          final char next2 = i + 2 < len ? text.charAt(i + 2) : '"';
          if (next1 == '"' && next2 == '"') {
            out.append("\\\"");
          } else {
            out.append('"');
          }
        }
        case ' ' -> {
          final boolean atLineStart = i == 0 || text.charAt(i - 1) == '\n';
          final boolean atLineEnd = i + 1 == len || text.charAt(i + 1) == '\n';
          if (atLineStart || atLineEnd) {
            out.append("\\s");
          } else {
            out.append(' ');
          }
        }
        default -> {
          if (ch < 0x20 || ch == 0x7f) {
            if (Character.isWhitespace(ch)) {
              out.append(String.format("\\%03o", (int) ch));
            } else {
              out.append(String.format("\\u%04x", (int) ch));
            }
          } else {
            out.append(ch);
          }
        }
      }
    }

    return out.toString();
  }
}
