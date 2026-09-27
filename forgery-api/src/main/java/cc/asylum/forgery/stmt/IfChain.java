package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class IfChain {

  private final List<Stmt> statements;
  private final int index;
  private final Expr condition;
  private final List<Stmt> thenBranch;
  private final List<IfStmt.ElseIf> elseIfs = new ArrayList<>();
  private List<Stmt> elseBranch = List.of();

  IfChain(
      final List<Stmt> statements,
      final int index,
      final Expr condition,
      final List<Stmt> thenBranch
  ) {
    this.statements = statements;
    this.index = index;
    this.condition = condition;
    this.thenBranch = thenBranch;
    this.replace();
  }

  public IfChain elseIf(final Expr condition, final Consumer<Block> body) {
    this.elseIfs.add(new IfStmt.ElseIf(condition, Block.consume(body).statements()));
    this.replace();
    return this;
  }

  public void else_(final Consumer<Block> body) {
    this.elseBranch = Block.consume(body).statements();
    this.replace();
  }

  public IfStmt freeze() {
    return new IfStmt(this.condition, this.thenBranch, this.elseIfs, this.elseBranch);
  }

  private void replace() {
    this.statements.set(this.index, this.freeze());
  }
}
