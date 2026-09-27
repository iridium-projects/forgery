package cc.asylum.forgery.type;

import cc.asylum.forgery.model.AnnotationUse;
import cc.asylum.forgery.model.TypeRef;
import java.util.function.Consumer;

public interface Annotatable<This extends Annotatable<This>> {

  This annotation(final AnnotationUse annotation);

  default This annotation(final Class<?> type) {
    return this.annotation(AnnotationUse.of(type));
  }

  default This annotation(final TypeRef type) {
    return this.annotation(AnnotationUse.of(type));
  }

  default This annotation(final Class<?> type, final Consumer<AnnotationUseBuilder> configure) {
    final AnnotationUseBuilder builder = new AnnotationUseBuilder(TypeRef.of(type));
    configure.accept(builder);
    return this.annotation(builder.build());
  }
}
