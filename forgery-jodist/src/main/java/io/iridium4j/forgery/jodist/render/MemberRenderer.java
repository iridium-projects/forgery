package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.model.AnnotationMemberSpec;
import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.FieldSpec;
import io.iridium4j.forgery.model.MethodSpec;
import io.iridium4j.forgery.model.Mods;
import io.iridium4j.forgery.model.ParameterSpec;
import io.iridium4j.forgery.model.RecordComponentSpec;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVar;
import io.iridium4j.forgery.stmt.Stmt;
import com.io7m.jodist.TypeName;
import com.io7m.jodist.TypeVariableName;
import javax.lang.model.element.Modifier;

/**
 * Converts model member declarations into Jodist specs.
 */
public final class MemberRenderer {

  private MemberRenderer() {
  }

  /**
   * Converts a field declaration to a Jodist field spec.
   *
   * @param field the field model
   * @return the Jodist field spec
   */
  public static com.io7m.jodist.FieldSpec field(final FieldSpec field) {
    final com.io7m.jodist.FieldSpec.Builder builder = com.io7m.jodist.FieldSpec.builder(
        TypeNames.of(field.type()),
        field.name(),
        Mods.array(field.modifiers())
    );

    for (final AnnotationUse annotation : field.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    field.javadoc().ifPresent(javadoc -> builder.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    field.initializer().ifPresent(init -> builder.initializer(ExprRenderer.render(init)));
    return builder.build();
  }

  /**
   * Converts a method declaration to a Jodist method spec.
   *
   * @param method the method model
   * @return the Jodist method spec
   */
  public static com.io7m.jodist.MethodSpec method(final MethodSpec method) {
    final com.io7m.jodist.MethodSpec.Builder builder;
    if (method.constructor()) {
      builder = com.io7m.jodist.MethodSpec.constructorBuilder();
    } else {
      builder = com.io7m.jodist.MethodSpec.methodBuilder(method.name())
          .returns(TypeNames.of(method.returnType()));
    }

    builder.addModifiers(Mods.array(method.modifiers()));
    for (final AnnotationUse annotation : method.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    if (method.overrides()) {
      builder.addAnnotation(Override.class);
    }

    method.javadoc().ifPresent(javadoc -> builder.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    for (final TypeVar typeVar : method.typeVariables()) {
      builder.addTypeVariable(typeVariable(typeVar));
    }

    for (final ParameterSpec parameter : method.parameters()) {
      builder.addParameter(parameter(parameter));
    }

    if (!method.parameters().isEmpty() && method.parameters().getLast().varargs()) {
      builder.varargs();
    }

    for (final TypeRef thrown : method.thrown()) {
      builder.addException(TypeNames.of(thrown));
    }

    for (final Stmt stmt : method.body()) {
      builder.addCode(StmtRenderer.render(stmt));
    }

    method.defaultValue().ifPresent(value -> builder.defaultValue(ExprRenderer.render(value.value())));
    return builder.build();
  }

  /**
   * Converts a parameter declaration to a Jodist parameter spec.
   *
   * @param parameter the parameter model
   * @return the Jodist parameter spec
   */
  public static com.io7m.jodist.ParameterSpec parameter(final ParameterSpec parameter) {
    final com.io7m.jodist.ParameterSpec.Builder builder = com.io7m.jodist.ParameterSpec.builder(
        TypeNames.of(parameter.type()),
        parameter.name(),
        Mods.array(parameter.modifiers())
    );

    for (final AnnotationUse annotation : parameter.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    return builder.build();
  }

  /**
   * Converts a record component to a Jodist record-component parameter spec.
   *
   * @param component the record component model
   * @return the Jodist parameter spec
   */
  public static com.io7m.jodist.ParameterSpec recordComponent(final RecordComponentSpec component) {
    final com.io7m.jodist.ParameterSpec.Builder builder = com.io7m.jodist.ParameterSpec.builder(
        TypeNames.of(component.type()),
        component.name()
    );

    for (final AnnotationUse annotation : component.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    component.javadoc().ifPresent(javadoc -> builder.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    return builder.build();
  }

  /**
   * Converts an annotation member to a Jodist method spec.
   *
   * @param member the annotation member model
   * @return the Jodist method spec
   */
  public static com.io7m.jodist.MethodSpec annotationMember(final AnnotationMemberSpec member) {
    final com.io7m.jodist.MethodSpec.Builder builder = com.io7m.jodist.MethodSpec.methodBuilder(member.name())
        .returns(TypeNames.of(member.type()))
        .addModifiers(Mods.array(member.modifiers()));

    if (member.modifiers().isEmpty()) {
      builder.addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT);
    }

    for (final AnnotationUse annotation : member.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    member.javadoc().ifPresent(javadoc -> builder.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    member.defaultValue().ifPresent(value -> builder.defaultValue(ExprRenderer.render(value)));
    return builder.build();
  }

  /**
   * Converts a type variable declaration to a Jodist type variable name.
   *
   * @param typeVar the type variable model
   * @return the Jodist type variable name
   */
  public static TypeVariableName typeVariable(final TypeVar typeVar) {
    if (typeVar.bounds().isEmpty()) {
      return TypeVariableName.get(typeVar.name());
    }

    return TypeVariableName.get(
        typeVar.name(),
        typeVar.bounds().stream().map(TypeNames::of).toArray(TypeName[]::new)
    );
  }
}
