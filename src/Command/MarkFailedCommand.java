package Command;

import model.Delivery;
import model.Volunteer;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class MarkFailedCommand implements DispatchCommand {
    private final Delivery delivery;
    private final RequestBoard board;
    private final ReliefRequest request;
    private final Volunteer volunteer;
    private final String reason;
    private String oldstatus;
    private String oldnote;
    private String oldrequeststatus;

    public MarkFailedCommand(Delivery delivery, RequestBoard board, ReliefRequest request, Volunteer volunteer, String reason) {
        this.delivery = delivery;
        this.board = board;
        this.request = request;
        this.volunteer = volunteer;
        this.reason = reason;
    }

    public void execute() {
        oldstatus = delivery.getstatus();
        oldnote = delivery.getnote();
        delivery.setstatus("failed");
        delivery.setnote(reason);
        if (volunteer != null) {
            volunteer.setbusy(false);
        }
        if (request != null) {
            oldrequeststatus = request.getstatus();
            board.changestatus(request, "delivery failed");
        }
    }

    public void undo() {
        delivery.setstatus(oldstatus);
        delivery.setnote(oldnote);
        if (volunteer != null) {
            volunteer.setbusy(true);
        }
        if (request != null) {
            board.changestatus(request, oldrequeststatus);
        }
    }

    public String describe() {
        return "mark " + delivery.getid() + " failed: " + reason;
    }
}
