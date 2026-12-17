package Factory;

public class EmergencyPartner extends Partner {

    public EmergencyPartner(String name, String contact, boolean active, int monthlylimit) {
        super(name, contact, active, monthlylimit);
    }

    @Override
    public ReliefRequest createrequest(String type, int quantity, String reason) {
        if (type.equals("food")) {
            return new FoodRequest(getname(), quantity, "high", reason);
        } else if (type.equals("hygiene")) {
            return new HygieneRequest(getname(), quantity, "high", reason);
        } else if (type.equals("shelter")) {
            return new ShelterRequest(getname(), quantity, "high", reason);
        }
        throw new IllegalArgumentException();
    }

    @Override
    public String kind() {
        return "emergency";
    }
}
