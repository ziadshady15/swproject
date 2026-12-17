package model;

public class StockLine {
    private String name;
    private int stock;
    private int reserved;
    private int available;
    private int minimum;
    private String expiry;
    private String flag;

    public StockLine(String name, int stock, int reserved, int available, int minimum, String expiry, String flag) {
        this.name = name;
        this.stock = stock;
        this.reserved = reserved;
        this.available = available;
        this.minimum = minimum;
        this.expiry = expiry;
        this.flag = flag;
    }

    public String getname() { return name; }
    public int getstock() { return stock; }
    public int getreserved() { return reserved; }
    public int getavailable() { return available; }
    public int getminimum() { return minimum; }
    public String getexpiry() { return expiry; }
    public String getflag() { return flag; }
}
