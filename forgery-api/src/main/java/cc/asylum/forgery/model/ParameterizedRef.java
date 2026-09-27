package cc.asylum.forgery.model;

import java.util.List;
import java.util.Objects;

public record ParameterizedRef(TypeRef raw, List<TypeRef> arguments) implements TypeRef {

  public ParameterizedRef {
    Objects.requireNonNull(raw, "raw");
    arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
  }
}
