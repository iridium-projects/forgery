package cc.asylum.forgery.model;

import java.util.EnumSet;
import java.util.Set;
import javax.lang.model.element.Modifier;

public final class Mods {

  private Mods() {
  }

  public static Set<Modifier> of(final Modifier... modifiers) {
    if (modifiers.length == 0) {
      return Set.of();
    }
    return Set.copyOf(EnumSet.of(modifiers[0], modifiers));
  }

  public static Set<Modifier> plus(final Set<Modifier> current, final Modifier modifier) {
    final EnumSet<Modifier> next = current.isEmpty()
        ? EnumSet.noneOf(Modifier.class)
        : EnumSet.copyOf(current);
    next.add(modifier);
    return Set.copyOf(next);
  }

  public static Set<Modifier> minus(final Set<Modifier> current, final Modifier modifier) {
    if (current.isEmpty()) {
      return current;
    }
    final EnumSet<Modifier> next = EnumSet.copyOf(current);
    next.remove(modifier);
    return Set.copyOf(next);
  }

  public static Modifier[] array(final Set<Modifier> modifiers) {
    return modifiers.toArray(Modifier[]::new);
  }
}
