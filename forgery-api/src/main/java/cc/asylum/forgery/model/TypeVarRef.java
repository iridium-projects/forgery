package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;

public record TypeVarRef(String name, List<TypeRef> bounds) implements TypeRef {

  public TypeVarRef {
    name = Names.requireIdentifier(name);
    bounds = List.copyOf(Objects.requireNonNull(bounds, "bounds"));
  }

  public TypeVarRef bound(final TypeRef bound) {
    final List<TypeRef> next = new java.util.ArrayList<>(this.bounds);
    next.add(bound);
    return new TypeVarRef(this.name, next);
  }
}
