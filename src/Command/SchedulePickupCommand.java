package Command;

import model.Delivery;

public class SchedulePickupCommand implements DispatchCommand {
    private final Delivery delivery;
    private final String time;
    private String oldtime;
    private String oldstatus;

    public SchedulePickupCommand(Delivery delivery, String time) {
        this.delivery = delivery;
        this.time = time;
    }

    public void execute() {
        oldtime = delivery.getpickuptime();
        oldstatus = delivery.getstatus();
        delivery.setpickuptime(time);
        delivery.setstatus("scheduled");
    }

    public void undo() {
        delivery.setpickuptime(oldtime);
        delivery.setstatus(oldstatus);
    }

    public String describe() {
        return "schedule pickup of " + delivery.getid() + " at " + time;
    }
}
