package cc.asylum.forgery.expr;

/** The {@code super} expression. */
public record SuperExpr() implements Expr {

  /** Shared singleton instance. */
  public static final SuperExpr INSTANCE = new SuperExpr();
}
