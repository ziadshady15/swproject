package Factory;

public class HygieneRequest extends ReliefRequest {

    public HygieneRequest(String partnername, int quantity, String urgency, String reason) {
        super(partnername, "hygiene", quantity, urgency, reason);
    }

    @Override
    public String requiredkit() {
        return "Hygiene Kit";
    }
}
