package io.iridium4j.forgery.model;

import java.util.Objects;

/**
 * Immutable model of a Javadoc comment body.
 *
 * @param text the Javadoc body text
 */
public record Javadoc(String text) {

  /**
   * Creates a Javadoc model, requiring non-null text.
   */
  public Javadoc {
    Objects.requireNonNull(text, "text");
  }
}
