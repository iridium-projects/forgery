package cc.asylum.forgery.model;

import cc.asylum.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

public record MethodSpec(
    String name,
    TypeRef returnType,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc,
    List<TypeVar> typeVariables,
    List<ParameterSpec> parameters,
    List<TypeRef> thrown,
    List<Stmt> body,
    Optional<ExprDefault> defaultValue,
    boolean constructor,
    boolean compactConstructor,
    boolean overrides
) {

  public MethodSpec {
    name = Names.requireMethodName(name, constructor);
    Objects.requireNonNull(returnType, "returnType");
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
    typeVariables = List.copyOf(Objects.requireNonNull(typeVariables, "typeVariables"));
    parameters = List.copyOf(Objects.requireNonNull(parameters, "parameters"));
    thrown = List.copyOf(Objects.requireNonNull(thrown, "thrown"));
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    Objects.requireNonNull(defaultValue, "defaultValue");
  }

  public record ExprDefault(cc.asylum.forgery.expr.Expr value) {

    public ExprDefault {
      Objects.requireNonNull(value, "value");
    }
  }
}
