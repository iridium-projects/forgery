package cc.asylum.forgery.model;

import java.util.Objects;

public record StaticImport(TypeRef type, String member) {

  public StaticImport {
    Objects.requireNonNull(type, "type");
    member = Names.requireStaticImportMember(member);
  }
}
