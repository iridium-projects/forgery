package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record TryStmt(
    List<Resource> resources,
    List<Stmt> body,
    List<CatchClause> catches,
    List<Stmt> finallyBody
) implements Stmt {

  public TryStmt {
    resources = List.copyOf(Objects.requireNonNull(resources, "resources"));
    body = List.copyOf(Objects.requireNonNull(body, "body"));
    catches = List.copyOf(Objects.requireNonNull(catches, "catches"));
    finallyBody = finallyBody == null ? List.of() : List.copyOf(finallyBody);
  }

  public record Resource(TypeRef type, String name, Expr initializer) {

    public Resource {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
      Objects.requireNonNull(initializer, "initializer");
    }
  }

  public record CatchClause(TypeRef type, String name, List<Stmt> body) {

    public CatchClause {
      Objects.requireNonNull(type, "type");
      name = Names.requireIdentifier(name);
      body = List.copyOf(Objects.requireNonNull(body, "body"));
    }
  }
}
