package io.iridium4j.forgery.jodist.render;

import io.iridium4j.forgery.expr.Expr;
import io.iridium4j.forgery.model.AnnotationMemberSpec;
import io.iridium4j.forgery.model.AnnotationUse;
import io.iridium4j.forgery.model.EnumConstantSpec;
import io.iridium4j.forgery.model.FieldSpec;
import io.iridium4j.forgery.model.MethodSpec;
import io.iridium4j.forgery.model.Mods;
import io.iridium4j.forgery.model.RecordComponentSpec;
import io.iridium4j.forgery.model.TypeDecl;
import io.iridium4j.forgery.model.TypeKind;
import io.iridium4j.forgery.model.TypeRef;
import io.iridium4j.forgery.model.TypeVar;
import io.iridium4j.forgery.stmt.Stmt;
import com.io7m.jodist.CodeBlock;
import com.io7m.jodist.TypeSpec;
import java.util.List;

/**
 * Converts a type declaration model into a Jodist type spec.
 */
public final class TypeRenderer {

  private TypeRenderer() {
  }

  /**
   * Renders a type declaration, including its members and nested types.
   *
   * @param decl the type declaration model
   * @return the Jodist type spec
   */
  public static TypeSpec render(final TypeDecl decl) {
    final TypeSpec.Builder builder = builderFor(decl);
    builder.addModifiers(Mods.array(decl.modifiers()));

    for (final AnnotationUse annotation : decl.annotations()) {
      builder.addAnnotation(AnnotationSpecs.of(annotation));
    }

    decl.javadoc().ifPresent(javadoc -> builder.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    for (final TypeVar typeVar : decl.typeVariables()) {
      builder.addTypeVariable(MemberRenderer.typeVariable(typeVar));
    }

    decl.superclass().ifPresent(superclass -> builder.superclass(TypeNames.of(superclass)));
    for (final TypeRef iface : decl.superinterfaces()) {
      builder.addSuperinterface(TypeNames.of(iface));
    }

    for (final TypeRef permitted : decl.permitted()) {
      builder.addPermittedSubclass(TypeNames.of(permitted));
    }

    for (final FieldSpec field : decl.fields()) {
      builder.addField(MemberRenderer.field(field));
    }

    for (final RecordComponentSpec component : decl.recordComponents()) {
      builder.addRecordComponent(MemberRenderer.recordComponent(component));
    }

    for (final EnumConstantSpec constant : decl.enumConstants()) {
      addEnumConstant(builder, constant);
    }

    for (final AnnotationMemberSpec member : decl.annotationMembers()) {
      builder.addMethod(MemberRenderer.annotationMember(member));
    }

    for (final MethodSpec method : decl.methods()) {
      if (method.compactConstructor()) {
        builder.compactConstructor(MemberRenderer.method(method));
      } else {
        builder.addMethod(MemberRenderer.method(method));
      }
    }

    for (final TypeDecl nested : decl.nested()) {
      builder.addType(render(nested));
    }

    addBlock(builder, decl.staticInitializer(), true);
    addBlock(builder, decl.instanceInitializer(), false);
    return builder.build();
  }

  private static TypeSpec.Builder builderFor(final TypeDecl decl) {
    return switch (decl.kind()) {
      case CLASS -> TypeSpec.classBuilder(decl.name());
      case INTERFACE -> TypeSpec.interfaceBuilder(decl.name());
      case RECORD -> TypeSpec.recordBuilder(decl.name());
      case ENUM -> TypeSpec.enumBuilder(decl.name());
      case ANNOTATION -> TypeSpec.annotationBuilder(decl.name());
    };
  }

  private static void addEnumConstant(final TypeSpec.Builder builder, final EnumConstantSpec constant) {
    if (constant.arguments().isEmpty() && constant.anonymousBody().isEmpty() && constant.javadoc().isEmpty()) {
      builder.addEnumConstant(constant.name());
      return;
    }

    final CodeBlock.Builder args = CodeBlock.builder();
    final List<Expr> arguments = constant.arguments();

    for (int i = 0; i < arguments.size(); i++) {
      if (i > 0) {
        args.add(", ");
      }
      args.add(ExprRenderer.render(arguments.get(i)));
    }

    final TypeSpec.Builder anonymous = TypeSpec.anonymousClassBuilder(args.build());
    constant.anonymousBody().ifPresent(body -> {
      for (final MethodSpec method : body.methods()) {
        anonymous.addMethod(MemberRenderer.method(method));
      }
      for (final FieldSpec field : body.fields()) {
        anonymous.addField(MemberRenderer.field(field));
      }
    });

    constant.javadoc().ifPresent(javadoc -> anonymous.addJavadoc("$L", Comments.javadoc(javadoc.text())));
    builder.addEnumConstant(constant.name(), anonymous.build());
  }

  private static void addBlock(final TypeSpec.Builder builder, final List<Stmt> statements, final boolean staticBlock) {
    if (statements.isEmpty()) {
      return;
    }

    final CodeBlock.Builder code = CodeBlock.builder();
    for (final Stmt stmt : statements) {
      code.add(StmtRenderer.render(stmt));
    }

    if (staticBlock) {
      builder.addStaticBlock(code.build());
    } else {
      builder.addInitializerBlock(code.build());
    }
  }
}
