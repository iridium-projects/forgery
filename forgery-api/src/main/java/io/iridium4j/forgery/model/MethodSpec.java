package io.iridium4j.forgery.model;

import io.iridium4j.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Immutable model of a method, constructor or compact constructor.
 *
 * @param name the method name, or {@code <init>} for a constructor
 * @param returnType the return type
 * @param modifiers the method modifiers
 * @param annotations the annotations on the method
 * @param javadoc the optional Javadoc
 * @param typeVariables the type variable declarations
 * @param parameters the parameters
 * @param thrown the declared exception types
 * @param body the method body statements
 * @param defaultValue the optional annotation member default value
 * @param constructor whether this is a constructor
 * @param compactConstructor whether this is a compact canonical constructor
 * @param overrides whether this method overrides a supertype method
 */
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

  /**
   * Creates a method model, validating the name and copying collections.
   */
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

  /**
   * Wraps a default value expression for an annotation member.
   *
   * @param value the default value expression
   */
  public record ExprDefault(io.iridium4j.forgery.expr.Expr value) {

    /**
     * Creates a default value wrapper, requiring a non-null expression.
     */
    public ExprDefault {
      Objects.requireNonNull(value, "value");
    }
  }
}
