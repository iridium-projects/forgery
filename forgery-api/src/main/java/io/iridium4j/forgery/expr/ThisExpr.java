package io.iridium4j.forgery.expr;

/** The {@code this} expression. */
public record ThisExpr() implements Expr {

  /** Shared singleton instance. */
  public static final ThisExpr INSTANCE = new ThisExpr();
}
