package cc.asylum.forgery.expr;

public enum UnaryOp {
  NOT("!"),
  NEGATE("-"),
  BIT_NOT("~");

  private final String symbol;

  UnaryOp(final String symbol) {
    this.symbol = symbol;
  }

  public String symbol() {
    return this.symbol;
  }
}
