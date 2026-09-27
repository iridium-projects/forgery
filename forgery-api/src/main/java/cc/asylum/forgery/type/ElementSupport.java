package cc.asylum.forgery.type;

import cc.asylum.forgery.model.AnnotationUse;
import cc.asylum.forgery.model.Javadoc;
import cc.asylum.forgery.model.Mods;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

public abstract class ElementSupport<This extends ElementSupport<This>>
    implements Modifiable<This>, Annotatable<This>, Documented<This> {

  protected final EnumSet<Modifier> modifiers = EnumSet.noneOf(Modifier.class);
  protected final List<AnnotationUse> annotations = new ArrayList<>();
  protected Javadoc javadoc;

  @SuppressWarnings("unchecked")
  protected final This self() {
    return (This) this;
  }

  @Override
  public final This modifiers(final Modifier... modifiers) {
    this.modifiers.clear();
    this.modifiers.addAll(Mods.of(modifiers));
    return this.self();
  }

  @Override
  public final This addModifier(final Modifier modifier) {
    this.modifiers.add(modifier);
    return this.self();
  }

  @Override
  public final Set<Modifier> modifiers() {
    return Set.copyOf(this.modifiers);
  }

  @Override
  public final This annotation(final AnnotationUse annotation) {
    this.annotations.add(annotation);
    return this.self();
  }

  @Override
  public final This javadoc(final String text) {
    this.javadoc = new Javadoc(text);
    return this.self();
  }

  protected final Optional<Javadoc> javadocOpt() {
    return Optional.ofNullable(this.javadoc);
  }
}
