package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;

public record TypeVar(String name, List<TypeRef> bounds) {

  public TypeVar {
    name = Names.requireIdentifier(name);
    bounds = List.copyOf(Objects.requireNonNull(bounds, "bounds"));
  }

  public static TypeVar of(final String name) {
    return new TypeVar(name, List.of());
  }
}
