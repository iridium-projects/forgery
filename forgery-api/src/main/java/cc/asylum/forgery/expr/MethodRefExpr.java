package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;

public record MethodRefExpr(Expr receiver, TypeRef owner, String name) implements Expr {

  public MethodRefExpr {
    if ((receiver == null) == (owner == null)) {
      throw new IllegalArgumentException("method ref requires exactly one of receiver or owner");
    }
    name = Names.requireMethodRefName(name);
  }
}
