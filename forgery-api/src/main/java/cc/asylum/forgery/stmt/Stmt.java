package cc.asylum.forgery.stmt;

public sealed interface Stmt
    permits ExprStmt, ReturnStmt, ThrowStmt, AssignStmt, LocalDeclStmt, IfStmt, WhileStmt, DoWhileStmt,
    ForStmt, ForEachStmt, SwitchStmt, TryStmt, SynchronizedStmt, BreakStmt, ContinueStmt, SuperCallStmt,
    ThisCallStmt, BlockStmt {
}
