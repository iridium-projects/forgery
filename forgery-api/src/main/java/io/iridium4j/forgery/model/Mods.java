package io.iridium4j.forgery.model;

import java.util.EnumSet;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Utility methods for working with immutable modifier sets.
 */
public final class Mods {

  private Mods() {
  }

  /**
   * Creates an immutable modifier set from the given modifiers.
   *
   * @param modifiers the modifiers to include
   * @return an immutable modifier set
   */
  public static Set<Modifier> of(final Modifier... modifiers) {
    if (modifiers.length == 0) {
      return Set.of();
    }
    return Set.copyOf(EnumSet.of(modifiers[0], modifiers));
  }

  /**
   * Returns a new set containing the given modifier added to the current set.
   *
   * @param current the current modifiers
   * @param modifier the modifier to add
   * @return the resulting immutable set
   */
  public static Set<Modifier> plus(final Set<Modifier> current, final Modifier modifier) {
    final EnumSet<Modifier> next = current.isEmpty()
        ? EnumSet.noneOf(Modifier.class)
        : EnumSet.copyOf(current);
    next.add(modifier);
    return Set.copyOf(next);
  }

  /**
   * Returns a new set with the given modifier removed.
   *
   * @param current the current modifiers
   * @param modifier the modifier to remove
   * @return the resulting immutable set
   */
  public static Set<Modifier> minus(final Set<Modifier> current, final Modifier modifier) {
    if (current.isEmpty()) {
      return current;
    }
    final EnumSet<Modifier> next = EnumSet.copyOf(current);
    next.remove(modifier);
    return Set.copyOf(next);
  }

  /**
   * Returns the modifiers as an array in declaration order.
   *
   * @param modifiers the modifiers
   * @return an array of modifiers
   */
  public static Modifier[] array(final Set<Modifier> modifiers) {
    return modifiers.toArray(Modifier[]::new);
  }
}
