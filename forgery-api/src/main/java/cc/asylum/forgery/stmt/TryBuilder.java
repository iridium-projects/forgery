package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class TryBuilder {

  private final List<TryStmt.Resource> resources = new ArrayList<>();
  private List<Stmt> body = List.of();
  private final List<TryStmt.CatchClause> catches = new ArrayList<>();
  private List<Stmt> finallyBody = List.of();

  public TryBuilder resource(final TypeRef type, final String name, final Expr initializer) {
    this.resources.add(new TryStmt.Resource(type, name, initializer));
    return this;
  }

  public TryBuilder resource(final Class<?> type, final String name, final Expr initializer) {
    return this.resource(TypeRef.of(type), name, initializer);
  }

  public TryBuilder body(final Consumer<Block> body) {
    this.body = Block.consume(body).statements();
    return this;
  }

  public TryBuilder catch_(final TypeRef type, final String name, final Consumer<Block> body) {
    this.catches.add(new TryStmt.CatchClause(type, name, Block.consume(body).statements()));
    return this;
  }

  public TryBuilder catch_(final Class<?> type, final String name, final Consumer<Block> body) {
    return this.catch_(TypeRef.of(type), name, body);
  }

  public TryBuilder finally_(final Consumer<Block> body) {
    this.finallyBody = Block.consume(body).statements();
    return this;
  }

  TryStmt build() {
    return new TryStmt(this.resources, this.body, this.catches, this.finallyBody);
  }
}
