package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.model.Names;
import cc.asylum.forgery.model.TypeRef;
import java.util.List;
import java.util.Objects;

public record SwitchCase(
    List<Expr> labels,
    TypeRef patternType,
    String patternName,
    Expr guard,
    List<Stmt> body,
    Expr yieldValue,
    boolean defaultCase
) {

  public SwitchCase {
    labels = List.copyOf(Objects.requireNonNull(labels, "labels"));
    patternName = Names.requireIdentifierOrNull(patternName);
    body = List.copyOf(Objects.requireNonNull(body, "body"));
  }
}
