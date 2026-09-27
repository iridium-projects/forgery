package cc.asylum.forgery.member;

import cc.asylum.forgery.model.RecordComponentSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.ElementSupport;

public final class RecordComponentBuilder extends ElementSupport<RecordComponentBuilder> {

  private final String name;
  private final TypeRef type;

  public RecordComponentBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  public RecordComponentSpec build() {
    return new RecordComponentSpec(this.name, this.type, this.annotations, this.javadocOpt());
  }
}
