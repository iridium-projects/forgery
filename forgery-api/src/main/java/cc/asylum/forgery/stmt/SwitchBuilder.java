package cc.asylum.forgery.stmt;

import cc.asylum.forgery.expr.Expr;
import cc.asylum.forgery.expr.SwitchExpr;
import cc.asylum.forgery.model.TypeRef;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class SwitchBuilder {

  private final Expr selector;
  private final List<SwitchCase> cases = new ArrayList<>();

  SwitchBuilder(final Expr selector) {
    this.selector = selector;
  }

  public SwitchBuilder case_(final Expr label, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(label), null, null, null, Block.consume(body).statements(), null, false));
    return this;
  }

  public SwitchBuilder case_(final Expr label, final Expr yieldValue) {
    this.cases.add(new SwitchCase(List.of(label), null, null, null, List.of(), yieldValue, false));
    return this;
  }

  public SwitchBuilder casePattern(final TypeRef type, final String name, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), type, name, null, Block.consume(body).statements(), null, false));
    return this;
  }

  public SwitchBuilder casePattern(final TypeRef type, final String name, final Expr guard, final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), type, name, guard, Block.consume(body).statements(), null, false));
    return this;
  }

  public SwitchBuilder default_(final Consumer<Block> body) {
    this.cases.add(new SwitchCase(List.of(), null, null, null, Block.consume(body).statements(), null, true));
    return this;
  }

  public SwitchBuilder defaultYield(final Expr value) {
    this.cases.add(new SwitchCase(List.of(), null, null, null, List.of(), value, true));
    return this;
  }

  SwitchStmt buildStmt() {
    return new SwitchStmt(this.selector, this.cases);
  }

  public SwitchExpr buildExpr() {
    return new SwitchExpr(this.selector, this.cases);
  }
}
