package cc.asylum.forgery.expr;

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

  public String symbol() {
    return this.symbol;
  }
}
