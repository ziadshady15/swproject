package Command;

public interface DispatchCommand {
    void execute();
    void undo();
    String describe();
}
