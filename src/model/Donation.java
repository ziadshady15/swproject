package model;

public class Donation {
    private String id;
    private DonationRecord record;

    public Donation(String id, DonationRecord record) {
        this.id = id;
        this.record = record;
    }

    public String getid() { return id; }
    public String getdonor() { return record.getdonor(); }
    public String getitem() { return record.getitem(); }
    public int getquantity() { return record.getquantity(); }
    public String getexpiry() { return record.getexpiry(); }
    public String getreceived() { return record.getreceived(); }
    public String getsource() { return record.getsource(); }

    public String toString() {
        return id + ": " + record;
    }
}
