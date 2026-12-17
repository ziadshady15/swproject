package Factory;

public class ShelterRequest extends ReliefRequest {

    public ShelterRequest(String partnername, int quantity, String urgency, String reason) {
        super(partnername, "shelter", quantity, urgency, reason);
    }

    @Override
    public String requiredkit() {
        return "Shelter Kit";
    }
}
