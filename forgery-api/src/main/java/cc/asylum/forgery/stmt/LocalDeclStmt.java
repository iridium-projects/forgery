package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.Objects;

/**
 * A local variable declaration statement.
 *
 * <p>When {@code inferred} is true the declaration uses {@code var} and thus
 * requires an initializer.
 *
 * @param name the variable name
 * @param type the declared type
 * @param initializer the initializer expression, or {@code null}
 * @param inferred whether the type is inferred with {@code var}
 */
public record LocalDeclStmt(String name, TypeRef type, Expr initializer, boolean inferred) implements Stmt {

  /** Canonical constructor; validates the name, type and inference contract. */
  public LocalDeclStmt {
    name = Names.requireIdentifier(name);
    Objects.requireNonNull(type, "type");
    if (inferred && initializer == null) {
      throw new IllegalArgumentException("inferred local requires initializer: " + name);
    }
  }
}
