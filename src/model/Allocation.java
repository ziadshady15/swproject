package model;

public class Allocation {
    private String id;
    private String requestid;
    private String partnername;
    private String kitname;
    private int requestedquantity;
    private int allocatedquantity;
    private String strategy;
    private String status;

    public Allocation(String id, String requestid, String partnername, String kitname, int requestedquantity, int allocatedquantity, String strategy, String status) {
        this.id = id;
        this.requestid = requestid;
        this.partnername = partnername;
        this.kitname = kitname;
        this.requestedquantity = requestedquantity;
        this.allocatedquantity = allocatedquantity;
        this.strategy = strategy;
        this.status = status;
    }

    public boolean isfull() {
        return allocatedquantity >= requestedquantity;
    }

    public String getid() { return id; }
    public String getrequestid() { return requestid; }
    public String getpartnername() { return partnername; }
    public String getkitname() { return kitname; }
    public int getrequestedquantity() { return requestedquantity; }
    public int getallocatedquantity() { return allocatedquantity; }
    public String getstrategy() { return strategy; }
    public String getstatus() { return status; }

    public void setid(String id) {
        this.id = id;
    }

    public void setstatus(String status) {
        this.status = status;
    }

    public String toString() {
        String name = id.isEmpty() ? "" : id + " ";
        return name + requestid + " " + partnername + ": " + allocatedquantity + "/" + requestedquantity + " " + kitname;
    }
}
