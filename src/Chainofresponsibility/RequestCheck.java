package Chainofresponsibility;

import Factory.ReliefRequest;

public abstract class RequestCheck {
    private RequestCheck next;

    public RequestCheck linkto(RequestCheck next) {
        this.next = next;
        return next;
    }

    protected void forward(ReliefRequest r) {
        if (next != null) next.handle(r);
    }

    public abstract void handle(ReliefRequest r);
}
