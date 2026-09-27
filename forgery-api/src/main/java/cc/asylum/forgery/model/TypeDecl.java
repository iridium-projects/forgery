package cc.asylum.forgery.model;

import cc.asylum.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

public record TypeDecl(
    TypeKind kind,
    String name,
    Set<Modifier> modifiers,
    List<AnnotationUse> annotations,
    Optional<Javadoc> javadoc,
    List<TypeVar> typeVariables,
    Optional<TypeRef> superclass,
    List<TypeRef> superinterfaces,
    List<TypeRef> permitted,
    List<FieldSpec> fields,
    List<MethodSpec> methods,
    List<RecordComponentSpec> recordComponents,
    List<EnumConstantSpec> enumConstants,
    List<AnnotationMemberSpec> annotationMembers,
    List<TypeDecl> nested,
    List<Stmt> staticInitializer,
    List<Stmt> instanceInitializer
) {

  public TypeDecl {
    Objects.requireNonNull(kind, "kind");
    name = Names.requireIdentifier(name);
    modifiers = Set.copyOf(Objects.requireNonNull(modifiers, "modifiers"));
    annotations = List.copyOf(Objects.requireNonNull(annotations, "annotations"));
    Objects.requireNonNull(javadoc, "javadoc");
    typeVariables = List.copyOf(Objects.requireNonNull(typeVariables, "typeVariables"));
    Objects.requireNonNull(superclass, "superclass");
    superinterfaces = List.copyOf(Objects.requireNonNull(superinterfaces, "superinterfaces"));
    permitted = List.copyOf(Objects.requireNonNull(permitted, "permitted"));
    fields = List.copyOf(Objects.requireNonNull(fields, "fields"));
    methods = List.copyOf(Objects.requireNonNull(methods, "methods"));
    recordComponents = List.copyOf(Objects.requireNonNull(recordComponents, "recordComponents"));
    enumConstants = List.copyOf(Objects.requireNonNull(enumConstants, "enumConstants"));
    annotationMembers = List.copyOf(Objects.requireNonNull(annotationMembers, "annotationMembers"));
    nested = List.copyOf(Objects.requireNonNull(nested, "nested"));
    staticInitializer = List.copyOf(Objects.requireNonNull(staticInitializer, "staticInitializer"));
    instanceInitializer = List.copyOf(Objects.requireNonNull(instanceInitializer, "instanceInitializer"));
  }

  public TypeRef asType() {
    return ClassRef.of(this.name);
  }
}
