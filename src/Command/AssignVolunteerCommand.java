package Command;

import model.Delivery;
import model.Volunteer;

public class AssignVolunteerCommand implements DispatchCommand {
    private final Delivery delivery;
    private final Volunteer volunteer;
    private String oldvolunteer;
    private String oldstatus;

    public AssignVolunteerCommand(Delivery delivery, Volunteer volunteer) {
        this.delivery = delivery;
        this.volunteer = volunteer;
    }

    public void execute() {
        oldvolunteer = delivery.getvolunteer();
        oldstatus = delivery.getstatus();
        delivery.setvolunteer(volunteer.getid());
        delivery.setstatus("assigned");
        volunteer.setbusy(true);
    }

    public void undo() {
        delivery.setvolunteer(oldvolunteer);
        delivery.setstatus(oldstatus);
        volunteer.setbusy(false);
    }

    public String describe() {
        return "assign volunteer " + volunteer.getid() + " (" + volunteer.getname() + ") to " + delivery.getid();
    }
}
