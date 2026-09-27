package cc.asylum.forgery.model;

import java.util.Objects;

public record ArrayRef(TypeRef component, int dimensions) implements TypeRef {

  public ArrayRef {
    Objects.requireNonNull(component, "component");
    if (dimensions < 1) {
      throw new IllegalArgumentException("dimensions must be >= 1");
    }
  }
}
