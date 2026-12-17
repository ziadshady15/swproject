package Chainofresponsibility;

import Factory.ReliefRequest;

public class RequiredFieldsCheck extends RequestCheck {

    public void handle(ReliefRequest r) {
        if (r.getpartnername() == null || r.getpartnername().isBlank()) {
            r.reject("partner is missing");
            return;
        }
        if (r.gettype() == null || r.gettype().isBlank()) {
            r.reject("request type is missing");
            return;
        }
        if (r.getquantity() <= 0) {
            r.reject("quantity must be more than 0");
            return;
        }
        if (r.getreason() == null || r.getreason().isBlank()) {
            r.reject("reason is required");
            return;
        }
        forward(r);
    }
}
