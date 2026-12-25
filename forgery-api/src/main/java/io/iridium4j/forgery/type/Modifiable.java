package io.iridium4j.forgery.type;

import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Fluent contract for model elements that carry Java modifiers.
 *
 * @param <This> the concrete builder type returned for method chaining
 */
public interface Modifiable<This extends Modifiable<This>> {

  /**
   * Replaces the modifiers with the given set.
   *
   * @param modifiers the modifiers to apply
   * @return this element for chaining
   */
  This modifiers(final Modifier... modifiers);

  /**
   * Adds a single modifier.
   *
   * @param modifier the modifier to add
   * @return this element for chaining
   */
  This addModifier(final Modifier modifier);

  /**
   * Returns an immutable snapshot of the current modifiers.
   *
   * @return the current modifiers
   */
  Set<Modifier> modifiers();

  /**
   * Adds the {@code public} modifier.
   *
   * @return this element for chaining
   */
  default This public_() {
    return this.addModifier(Modifier.PUBLIC);
  }

  /**
   * Adds the {@code private} modifier.
   *
   * @return this element for chaining
   */
  default This private_() {
    return this.addModifier(Modifier.PRIVATE);
  }

  /**
   * Adds the {@code protected} modifier.
   *
   * @return this element for chaining
   */
  default This protected_() {
    return this.addModifier(Modifier.PROTECTED);
  }

  /**
   * Adds the {@code abstract} modifier.
   *
   * @return this element for chaining
   */
  default This abstract_() {
    return this.addModifier(Modifier.ABSTRACT);
  }

  /**
   * Adds the {@code final} modifier.
   *
   * @return this element for chaining
   */
  default This final_() {
    return this.addModifier(Modifier.FINAL);
  }

  /**
   * Adds the {@code static} modifier.
   *
   * @return this element for chaining
   */
  default This static_() {
    return this.addModifier(Modifier.STATIC);
  }

  /**
   * Adds the {@code sealed} modifier.
   *
   * @return this element for chaining
   */
  default This sealed_() {
    return this.addModifier(Modifier.SEALED);
  }

  /**
   * Adds the {@code non-sealed} modifier.
   *
   * @return this element for chaining
   */
  default This nonSealed_() {
    return this.addModifier(Modifier.NON_SEALED);
  }

  /**
   * Adds the {@code default} modifier.
   *
   * @return this element for chaining
   */
  default This default_() {
    return this.addModifier(Modifier.DEFAULT);
  }

  /**
   * Adds the {@code synchronized} modifier.
   *
   * @return this element for chaining
   */
  default This synchronized_() {
    return this.addModifier(Modifier.SYNCHRONIZED);
  }

  /**
   * Adds the {@code native} modifier.
   *
   * @return this element for chaining
   */
  default This native_() {
    return this.addModifier(Modifier.NATIVE);
  }

  /**
   * Adds the {@code volatile} modifier.
   *
   * @return this element for chaining
   */
  default This volatile_() {
    return this.addModifier(Modifier.VOLATILE);
  }

  /**
   * Adds the {@code transient} modifier.
   *
   * @return this element for chaining
   */
  default This transient_() {
    return this.addModifier(Modifier.TRANSIENT);
  }

  /**
   * Adds the {@code strictfp} modifier.
   *
   * @return this element for chaining
   */
  default This strictfp_() {
    return this.addModifier(Modifier.STRICTFP);
  }
}
