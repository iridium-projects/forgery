package io.iridium4j.forgery.model;

/**
 * The kind of a Java type declaration.
 */
public enum TypeKind {
  /** A class declaration. */
  CLASS,
  /** An interface declaration. */
  INTERFACE,
  /** A record declaration. */
  RECORD,
  /** An enum declaration. */
  ENUM,
  /** An annotation type declaration. */
  ANNOTATION
}
