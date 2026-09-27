package cc.asylum.forgery.type;

import java.util.Set;
import javax.lang.model.element.Modifier;

public interface Modifiable<This extends Modifiable<This>> {

  This modifiers(final Modifier... modifiers);

  This addModifier(final Modifier modifier);

  Set<Modifier> modifiers();

  default This public_() {
    return this.addModifier(Modifier.PUBLIC);
  }

  default This private_() {
    return this.addModifier(Modifier.PRIVATE);
  }

  default This protected_() {
    return this.addModifier(Modifier.PROTECTED);
  }

  default This abstract_() {
    return this.addModifier(Modifier.ABSTRACT);
  }

  default This final_() {
    return this.addModifier(Modifier.FINAL);
  }

  default This static_() {
    return this.addModifier(Modifier.STATIC);
  }

  default This sealed_() {
    return this.addModifier(Modifier.SEALED);
  }

  default This nonSealed_() {
    return this.addModifier(Modifier.NON_SEALED);
  }

  default This default_() {
    return this.addModifier(Modifier.DEFAULT);
  }

  default This synchronized_() {
    return this.addModifier(Modifier.SYNCHRONIZED);
  }

  default This native_() {
    return this.addModifier(Modifier.NATIVE);
  }

  default This volatile_() {
    return this.addModifier(Modifier.VOLATILE);
  }

  default This transient_() {
    return this.addModifier(Modifier.TRANSIENT);
  }

  default This strictfp_() {
    return this.addModifier(Modifier.STRICTFP);
  }
}
