package io.iridium4j.forgery.jodist.render;

import java.util.Objects;

/**
 * Escapes Javadoc and file comment text before it is passed to Jodist.
 *
 * <p>Doubling backslashes ensures every backslash run has even length,
 * preventing {@code javac} from interpreting {@code \u005cuXXXX} Unicode
 * escapes (JLS §3.3) that could forge comment terminators or line breaks.
 * Replacing {@code *&#47;} prevents premature termination of block comments.
 */
final class Comments {

  private Comments() {
  }

  /**
   * Escapes text intended for a Javadoc comment body.
   *
   * @param text the raw Javadoc text
   * @return the escaped Javadoc text
   */
  static String javadoc(final String text) {
    return escape(text);
  }

  /**
   * Escapes text intended for a file-level comment.
   *
   * @param text the raw file comment text
   * @return the escaped file comment text
   */
  static String fileComment(final String text) {
    return escape(text);
  }

  private static String escape(final String text) {
    Objects.requireNonNull(text, "text");
    return text.replace("\\", "\\\\").replace("*/", "*&#47;");
  }
}
