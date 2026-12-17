package Chainofresponsibility;

import Factory.ReliefRequest;

public class ApproveRequest extends RequestCheck {

    public void handle(ReliefRequest r) {
        r.approve();
    }
}
