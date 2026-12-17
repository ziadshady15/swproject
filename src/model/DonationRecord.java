package model;

public class DonationRecord {
    private String donor;
    private String item;
    private int quantity;
    private String expiry;
    private String received;
    private String source;

    public DonationRecord(String donor, String item, int quantity, String expiry, String received, String source) {
        this.donor = donor;
        this.item = item;
        this.quantity = quantity;
        this.expiry = expiry;
        this.received = received;
        this.source = source;
    }

    public String getdonor() { return donor; }
    public String getitem() { return item; }
    public int getquantity() { return quantity; }
    public String getexpiry() { return expiry; }
    public String getreceived() { return received; }
    public String getsource() { return source; }

    public String toString() {
        return quantity + " x " + item + " from " + donor + " (expires " + expiry + ", received " + received + ", via " + source + ")";
    }
}
