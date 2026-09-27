package cc.asylum.forgery.expr;

import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.stmt.Stmt;
import java.util.List;
import java.util.Objects;

public record LambdaExpr(List<String> parameters, Expr expressionBody, List<Stmt> blockBody) implements Expr {

  public LambdaExpr {
    parameters = List.copyOf(Objects.requireNonNull(parameters, "parameters"));
    for (final String parameter : parameters) {
      Names.requireIdentifier(parameter);
    }
    blockBody = List.copyOf(Objects.requireNonNull(blockBody, "blockBody"));
  }
}
