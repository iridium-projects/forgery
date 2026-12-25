package io.iridium4j.forgery.expr;

/**
 * The set of binary operators supported by {@link BinaryExpr}.
 */
public enum BinaryOp {
  EQ("=="),
  NE("!="),
  LT("<"),
  LE("<="),
  GT(">"),
  GE(">="),
  AND("&&"),
  OR("||"),
  PLUS("+"),
  MINUS("-"),
  TIMES("*"),
  DIV("/"),
  REM("%"),
  BIT_AND("&"),
  BIT_OR("|"),
  BIT_XOR("^"),
  SHL("<<"),
  SHR(">>"),
  USHR(">>>");

  private final String symbol;

  BinaryOp(final String symbol) {
    this.symbol = symbol;
  }

  /**
   * Returns the Java source symbol for this operator.
   */
  public String symbol() {
    return this.symbol;
  }
}
