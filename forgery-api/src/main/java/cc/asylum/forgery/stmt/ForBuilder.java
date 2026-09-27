package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ForBuilder {

  private final List<Stmt> init = new ArrayList<>();
  private Expr condition;
  private final List<Stmt> update = new ArrayList<>();
  private List<Stmt> body = List.of();

  public ForBuilder init(final Stmt stmt) {
    this.init.add(stmt);
    return this;
  }

  public ForBuilder condition(final Expr condition) {
    this.condition = condition;
    return this;
  }

  public ForBuilder update(final Stmt stmt) {
    this.update.add(stmt);
    return this;
  }

  public ForBuilder body(final Consumer<Block> body) {
    this.body = Block.consume(body).statements();
    return this;
  }

  ForStmt build() {
    return new ForStmt(this.init, this.condition, this.update, this.body);
  }
}
