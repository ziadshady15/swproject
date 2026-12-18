package Chainofresponsibility;

import Factory.ReliefRequest;

public class ReviewerCheck extends RequestCheck {

    public void handle(ReliefRequest r) {
        if (r.getreviewdecision().isEmpty()) {
            r.waitforreview();
            return;
        }
        if (r.getreviewdecision().equals("reject")) {
            r.reject("coordinator review: " + r.getreviewnote());
            return;
        }
        forward(r);
    }
}
