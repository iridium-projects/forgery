package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;

public record WildcardRef(List<TypeRef> extendsBounds, List<TypeRef> superBounds) implements TypeRef {

  public WildcardRef {
    extendsBounds = List.copyOf(Objects.requireNonNull(extendsBounds, "extendsBounds"));
    superBounds = List.copyOf(Objects.requireNonNull(superBounds, "superBounds"));
  }

  public static WildcardRef unbounded() {
    return new WildcardRef(List.of(), List.of());
  }

  public static WildcardRef extends_(final TypeRef bound) {
    return new WildcardRef(List.of(bound), List.of());
  }

  public static WildcardRef super_(final TypeRef bound) {
    return new WildcardRef(List.of(), List.of(bound));
  }
}
