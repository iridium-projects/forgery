package cc.asylum.forgery.member;

import cc.asylum.forgery.model.ParameterSpec;
import cc.asylum.forgery.model.TypeRef;
import cc.asylum.forgery.type.ElementSupport;
import javax.lang.model.element.Modifier;

public final class ParameterBuilder extends ElementSupport<ParameterBuilder> {

  private final String name;
  private final TypeRef type;
  private boolean varargs;

  public ParameterBuilder(final String name, final TypeRef type) {
    this.name = name;
    this.type = type;
  }

  public ParameterBuilder varargs() {
    this.varargs = true;
    return this;
  }

  public ParameterBuilder final_() {
    return this.addModifier(Modifier.FINAL);
  }

  public ParameterSpec build() {
    return new ParameterSpec(
      this.name,
      this.type,
      this.modifiers(),
      this.annotations,
      this.varargs);
  }
}
