package io.iridium4j.forgery.model;

import java.util.Objects;

/**
 * Immutable model of a static import declaration.
 *
 * @param type the type declaring the imported member
 * @param member the imported member name, or {@code *} for all members
 */
public record StaticImport(TypeRef type, String member) {

  /**
   * Creates a static import, validating the type and member name.
   */
  public StaticImport {
    Objects.requireNonNull(type, "type");
    member = Names.requireStaticImportMember(member);
  }
}
