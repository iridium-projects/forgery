package io.iridium4j.forgery.expr;

import java.util.Objects;

/**
 * An array element access expression, {@code array[index]}.
 *
 * @param array the array expression
 * @param index the index expression
 */
public record ArrayGetExpr(Expr array, Expr index) implements Expr {

  /** Canonical constructor; validates that no component is {@code null}. */
  public ArrayGetExpr {
    Objects.requireNonNull(array, "array");
    Objects.requireNonNull(index, "index");
  }
}
