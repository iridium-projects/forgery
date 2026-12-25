package io.iridium4j.forgery.expr;

/** The set of unary operators supported by {@link UnaryExpr}. */
public enum UnaryOp {
  NOT("!"),
  NEGATE("-"),
  BIT_NOT("~");

  private final String symbol;

  UnaryOp(final String symbol) {
    this.symbol = symbol;
  }

  /** Returns the Java source symbol for this operator. */
  public String symbol() {
    return this.symbol;
  }
}
