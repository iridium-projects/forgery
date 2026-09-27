package cc.asylum.forgery.expr;

public record SuperExpr() implements Expr {

  public static final SuperExpr INSTANCE = new SuperExpr();
}
