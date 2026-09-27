package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import java.util.List;
import java.util.Objects;

public record IfStmt(Expr condition, List<Stmt> thenBranch, List<ElseIf> elseIfs, List<Stmt> elseBranch)
    implements Stmt {

  public IfStmt {
    Objects.requireNonNull(condition, "condition");
    thenBranch = List.copyOf(Objects.requireNonNull(thenBranch, "thenBranch"));
    elseIfs = List.copyOf(Objects.requireNonNull(elseIfs, "elseIfs"));
    elseBranch = elseBranch == null ? List.of() : List.copyOf(elseBranch);
  }

  public record ElseIf(Expr condition, List<Stmt> body) {

    public ElseIf {
      Objects.requireNonNull(condition, "condition");
      body = List.copyOf(Objects.requireNonNull(body, "body"));
    }
  }
}
