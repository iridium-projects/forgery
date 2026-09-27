package cc.asylum.forgery.expr;

public record ThisExpr() implements Expr {

  public static final ThisExpr INSTANCE = new ThisExpr();
}
