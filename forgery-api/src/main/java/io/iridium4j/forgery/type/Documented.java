package io.iridium4j.forgery.type;

/**
 * Fluent contract for model elements that may carry Javadoc.
 *
 * @param <This> the concrete builder type returned for method chaining
 */
public interface Documented<This extends Documented<This>> {

  /**
   * Sets the Javadoc text for this element.
   *
   * @param text the Javadoc body
   * @return this element for chaining
   */
  This javadoc(final String text);
}
