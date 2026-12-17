package Command;

import Singleton.Inventory;
import model.Delivery;
import model.Volunteer;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class ConfirmHandoffCommand implements DispatchCommand {
    private final Delivery delivery;
    private final Inventory inventory;
    private final RequestBoard board;
    private final ReliefRequest request;
    private final Volunteer volunteer;
    private boolean saved = false;

    public ConfirmHandoffCommand(Delivery delivery, Inventory inventory, RequestBoard board, ReliefRequest request, Volunteer volunteer) {
        this.delivery = delivery;
        this.inventory = inventory;
        this.board = board;
        this.request = request;
        this.volunteer = volunteer;
    }

    public void execute() {
        delivery.setstatus("delivered");
        delivery.getallocation().setstatus("delivered");
        inventory.ship(delivery.getallocation().getkitname(), delivery.getallocation().getallocatedquantity());
        if (volunteer != null) {
            volunteer.setbusy(false);
        }
        if (request != null) {
            board.changestatus(request, delivery.getallocation().isfull() ? "delivered" : "partly delivered");
        }
        saved = true;
    }

    public void undo() {
        if (saved) {
            throw new IllegalStateException("handoff of " + delivery.getid() + " is already confirmed and saved, it cannot be cancelled");
        }
    }

    public String describe() {
        return "confirm handoff of " + delivery.getid() + " (" + delivery.getallocation().getallocatedquantity() + " " + delivery.getallocation().getkitname() + ")";
    }
}
