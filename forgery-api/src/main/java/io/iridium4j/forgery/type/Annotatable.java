package io.iridium4j.forgery.type;

import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.TypeRef;
import java.util.function.Consumer;

/**
 * Fluent contract for model elements that may carry annotations.
 *
 * @param <This> the concrete builder type returned for method chaining
 */
public interface Annotatable<This extends Annotatable<This>> {

  /**
   * Adds an already-built annotation use to this element.
   *
   * @param annotation the annotation to add
   * @return this element for chaining
   */
  This annotation(final AnnotationUse annotation);

  /**
   * Adds an annotation of the given type with no members.
   *
   * @param type the annotation type
   * @return this element for chaining
   */
  default This annotation(final Class<?> type) {
    return this.annotation(AnnotationUse.of(type));
  }

  /**
   * Adds an annotation of the given type reference with no members.
   *
   * @param type the annotation type reference
   * @return this element for chaining
   */
  default This annotation(final TypeRef type) {
    return this.annotation(AnnotationUse.of(type));
  }

  /**
   * Adds an annotation configured through a builder callback.
   *
   * @param type the annotation type
   * @param configure callback receiving the annotation builder
   * @return this element for chaining
   */
  default This annotation(final Class<?> type, final Consumer<AnnotationUseBuilder> configure) {
    final AnnotationUseBuilder builder = new AnnotationUseBuilder(TypeRef.of(type));
    configure.accept(builder);
    return this.annotation(builder.build());
  }
}
