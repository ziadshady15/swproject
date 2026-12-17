package Factory;

public class FoodRequest extends ReliefRequest {

    public FoodRequest(String partnername, int quantity, String urgency, String reason) {
        super(partnername, "food", quantity, urgency, reason);
    }

    @Override
    public String requiredkit() {
        return "Food Kit";
    }
}
