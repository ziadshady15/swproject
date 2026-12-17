package Factory;

import Chainofresponsibility.VerificationChain;

public class Partner {
    private String name;
    private String contact;
    private boolean active;
    private int monthlylimit;
    private RequestBoard board;
    private VerificationChain chain;

    public Partner(String name, String contact, boolean active, int monthlylimit) {
        this.name = name;
        this.contact = contact;
        this.active = active;
        this.monthlylimit = monthlylimit;
    }

    public void connect(RequestBoard board, VerificationChain chain) {
        this.board = board;
        this.chain = chain;
    }

    public ReliefRequest createrequest(String type, int quantity, String reason) {
        if (type.equals("food")) {
            return new FoodRequest(name, quantity, "medium", reason);
        } else if (type.equals("hygiene")) {
            return new HygieneRequest(name, quantity, "low", reason);
        } else if (type.equals("shelter")) {
            return new ShelterRequest(name, quantity, "medium", reason);
        }
        throw new IllegalArgumentException();
    }

    public ReliefRequest submitrequest(String type, int quantity, String reason) {
        ReliefRequest request = createrequest(type, quantity, reason);
        board.add(request);
        chain.check(request);
        return request;
    }

    public String kind() {
        return "standard";
    }

    public String getname() { return name; }
    public String getcontact() { return contact; }
    public boolean isactive() { return active; }
    public int getmonthlylimit() { return monthlylimit; }

    public void setactive(boolean active) {
        this.active = active;
    }

    public String toString() {
        return name + " (" + kind() + ", limit " + monthlylimit + (active ? ", active)" : ", inactive)");
    }
}
