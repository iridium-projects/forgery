package io.iridium4j.forgery.stmt;

/**
 * A sealed hierarchy of Java statement AST nodes.
 *
 * <p>Instances are immutable descriptions of statements that a backend renders
 * to Java source.
 */
public sealed interface Stmt
    permits ExprStmt, ReturnStmt, ThrowStmt, AssignStmt, LocalDeclStmt, IfStmt, WhileStmt, DoWhileStmt,
    ForStmt, ForEachStmt, SwitchStmt, TryStmt, SynchronizedStmt, BreakStmt, ContinueStmt, SuperCallStmt,
    ThisCallStmt, BlockStmt {
}
