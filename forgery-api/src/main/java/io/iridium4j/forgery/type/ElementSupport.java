package io.iridium4j.forgery.type;

import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.Javadoc;
import io.iridium4j.forgery.model.Mods;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Shared mutable base for builders of annotated, modified and documented
 * model elements.
 *
 * <p>Subclasses supply their concrete type through the {@code This}
 * parameter to enable fluent chaining.
 *
 * @param <This> the concrete builder type
 */
public abstract class ElementSupport<This extends ElementSupport<This>>
    implements Modifiable<This>, Annotatable<This>, Documented<This> {

  /** The modifiers currently applied to this element. */
  protected final EnumSet<Modifier> modifiers = EnumSet.noneOf(Modifier.class);
  /** The annotations currently applied to this element. */
  protected final List<AnnotationUse> annotations = new ArrayList<>();
  /** The Javadoc text, or {@code null} when unset. */
  protected Javadoc javadoc;

  /**
   * Returns this instance typed as the concrete builder type.
   *
   * @return this builder
   */
  @SuppressWarnings("unchecked")
  protected final This self() {
    return (This) this;
  }

  /**
   * Replaces the modifiers with the given set.
   *
   * @param modifiers the modifiers to apply
   * @return this builder for chaining
   */
  @Override
  public final This modifiers(final Modifier... modifiers) {
    this.modifiers.clear();
    this.modifiers.addAll(Mods.of(modifiers));
    return this.self();
  }

  /**
   * Adds a single modifier.
   *
   * @param modifier the modifier to add
   * @return this builder for chaining
   */
  @Override
  public final This addModifier(final Modifier modifier) {
    this.modifiers.add(modifier);
    return this.self();
  }

  /**
   * Returns an immutable snapshot of the current modifiers.
   *
   * @return the current modifiers
   */
  @Override
  public final Set<Modifier> modifiers() {
    return Set.copyOf(this.modifiers);
  }

  /**
   * Adds an annotation use.
   *
   * @param annotation the annotation to add
   * @return this builder for chaining
   */
  @Override
  public final This annotation(final AnnotationUse annotation) {
    this.annotations.add(annotation);
    return this.self();
  }

  /**
   * Sets the Javadoc text.
   *
   * @param text the Javadoc body
   * @return this builder for chaining
   */
  @Override
  public final This javadoc(final String text) {
    this.javadoc = new Javadoc(text);
    return this.self();
  }

  /**
   * Returns the Javadoc, if one has been set.
   *
   * @return the optional Javadoc
   */
  protected final Optional<Javadoc> javadocOpt() {
    return Optional.ofNullable(this.javadoc);
  }
}
