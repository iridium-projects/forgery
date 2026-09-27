package cc.asylum.forgery.jodist.render;

import com.io7m.jodist.CodeBlock;

final class Literals {

  private Literals() {
  }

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
    return text.replace("\\", "\\\\").replace("\"\"\"", "\\\"\"\"");
  }
}
