package Command;

import Singleton.AuditLog;
import java.util.ArrayDeque;
import java.util.Deque;

public class DispatchManager {//queue
    private final Deque<DispatchCommand> undostack = new ArrayDeque<>();
    private final Deque<DispatchCommand> redostack = new ArrayDeque<>();
    private final String user;

    public DispatchManager(String user) {
        this.user = user;
    }

    public String run(DispatchCommand c) {
        c.execute();
        undostack.push(c);
        redostack.clear();
        AuditLog.getinstance().log(user, "run: " + c.describe());
        return "done: " + c.describe();
    }

    public String cancel() {
        if (undostack.isEmpty()) return "nothing to cancel";
        DispatchCommand c = undostack.pop();
        try {
            c.undo();
        } catch (IllegalStateException e) {
            undostack.push(c);
            AuditLog.getinstance().log(user, "cancel refused: " + c.describe());
            return "cancel refused: " + e.getMessage();
        }
        redostack.push(c);
        AuditLog.getinstance().log(user, "cancel: " + c.describe());
        return "cancelled: " + c.describe();
    }

    public String retry() {
        if (redostack.isEmpty()) return "nothing to retry";
        DispatchCommand c = redostack.pop();
        c.execute();
        undostack.push(c);
        AuditLog.getinstance().log(user, "retry: " + c.describe());
        return "retried: " + c.describe();
    }

    public String nextcancel() {
        if (undostack.isEmpty()) return "";
        return undostack.peek().describe();
    }

    public String nextretry() {
        if (redostack.isEmpty()) return "";
        return redostack.peek().describe();
    }
}
