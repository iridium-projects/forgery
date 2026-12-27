package io.iridium4j.forgery.model;

import io.iridium4j.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.lang.model.element.Modifier;

/**
 * Immutable model of a Java type declaration.
 *
 * @param kind the declaration kind
 * @param name the type name
 * @param modifiers the type modifiers
 * @param annotations the annotations on the type
 * @param javadoc the optional Javadoc
 * @param typeVariables the type variable declarations
 * @param superclass the optional superclass
 * @param superinterfaces the implemented or extended interfaces
 * @param permitted the permitted subtypes for a sealed type
 * @param fields the field declarations
 * @param methods the method declarations
 * @param recordComponents the record components
 * @param enumConstants the enum constants
 * @param annotationMembers the annotation members
 * @param nested the nested type declarations
 * @param staticInitializer the static initializer statements
 * @param instanceInitializer the instance initializer statements
 */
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

  /**
   * Creates a type declaration, validating names and copying collections.
   */
  public TypeDecl {
    Objects.requireNonNull(kind, "kind");
    name = Names.requireTypeIdentifier(name);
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

  /**
   * Returns this declaration as a type reference.
   *
   * @return a class reference for this type's name
   */
  public TypeRef asType() {
    return ClassRef.of(this.name);
  }
}
