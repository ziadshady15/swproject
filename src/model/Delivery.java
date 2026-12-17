package model;

public class Delivery {
    private String id;
    private Allocation allocation;
    private String volunteer;
    private String pickuptime;
    private String status;
    private String note;

    public Delivery(String id, Allocation allocation, String volunteer, String pickuptime, String status, String note) {
        this.id = id;
        this.allocation = allocation;
        this.volunteer = volunteer;
        this.pickuptime = pickuptime;
        this.status = status;
        this.note = note;
    }

    public String getid() { return id; }
    public Allocation getallocation() { return allocation; }
    public String getvolunteer() { return volunteer; }
    public String getpickuptime() { return pickuptime; }
    public String getstatus() { return status; }
    public String getnote() { return note; }

    public void setvolunteer(String volunteer) {
        this.volunteer = volunteer;
    }

    public void setpickuptime(String pickuptime) {
        this.pickuptime = pickuptime;
    }

    public void setstatus(String status) {
        this.status = status;
    }

    public void setnote(String note) {
        this.note = note;
    }

    public String toString() {
        String who = volunteer.isEmpty() ? "no volunteer" : volunteer;
        String time = pickuptime.isEmpty() ? "no pickup time" : pickuptime;
        String extra = note.isEmpty() ? "" : " (" + note + ")";
        return id + " " + allocation.getallocatedquantity() + " " + allocation.getkitname() + " to " + allocation.getpartnername()
                + " | " + who + " | " + time + " | " + status + extra;
    }
}
