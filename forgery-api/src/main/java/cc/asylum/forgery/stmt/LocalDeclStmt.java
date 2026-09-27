package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

public record LocalDeclStmt(String name, TypeRef type, Expr initializer, boolean inferred) implements Stmt {

  public LocalDeclStmt {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    if (inferred && initializer == null) {
      throw new IllegalArgumentException("inferred local requires initializer: " + name);
    }
  }
}
