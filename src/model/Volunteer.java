package model;

public class Volunteer {
    private String id;
    private String name;
    private String days;
    private boolean busy;

    public Volunteer(String id, String name, String days, boolean busy) {
        this.id = id;
        this.name = name;
        this.days = days;
        this.busy = busy;
    }

    public String getid() { return id; }
    public String getname() { return name; }
    public String getdays() { return days; }
    public boolean isbusy() { return busy; }

    public void setbusy(boolean busy) {
        this.busy = busy;
    }

    public String toString() {
        return id + " " + name + " (" + days + ")" + (busy ? " busy" : " free");
    }
}
