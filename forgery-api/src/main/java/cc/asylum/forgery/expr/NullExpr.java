package cc.asylum.forgery.expr;

public record NullExpr() implements Expr {

  public static final NullExpr INSTANCE = new NullExpr();
}
