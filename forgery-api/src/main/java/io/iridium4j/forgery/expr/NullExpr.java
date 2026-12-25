package io.iridium4j.forgery.expr;

/** The {@code null} literal expression. */
public record NullExpr() implements Expr {

  /** Shared singleton instance. */
  public static final NullExpr INSTANCE = new NullExpr();
}
